
package dev.gatewaydemo.gateway;

import java.time.Duration;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;

import io.micrometer.core.instrument.MeterRegistry;
import reactor.core.publisher.Mono;

@SpringBootApplication
@RestController
public class GatewayApplication {

    private final ReactiveStringRedisTemplate redis;
    private final WebClient client = WebClient.builder().build();
    private final MeterRegistry meters;

    private final Map<String, List<String>> services = new HashMap<>();
    private final Map<String, AtomicInteger> rr = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> active = new ConcurrentHashMap<>();
    private final Map<String, Breaker> breakers = new ConcurrentHashMap<>();

    private final AtomicLong total = new AtomicLong();
    private final AtomicLong blocked = new AtomicLong();
    private final AtomicLong failed = new AtomicLong();

    private final int userMax = Integer.parseInt(
            System.getenv().getOrDefault("RATE_LIMIT_USER_MAX", "20"));

    private final int ipMax = Integer.parseInt(
            System.getenv().getOrDefault("RATE_LIMIT_IP_MAX", "40"));

    private final int window = Integer.parseInt(
            System.getenv().getOrDefault("RATE_LIMIT_WINDOW_SECONDS", "60"));

    private final String strategy = System.getenv().getOrDefault(
            "LOAD_BALANCING_STRATEGY", "ROUND_ROBIN");

    private static final String LUA =
            "local k=KEYS[1]; " +
            "local now=tonumber(ARGV[1]); " +
            "local cutoff=tonumber(ARGV[2]); " +
            "local lim=tonumber(ARGV[3]); " +
            "local member=ARGV[4]; " +
            "redis.call('ZREMRANGEBYSCORE',k,0,cutoff); " +
            "local n=redis.call('ZCARD',k); " +
            "if n>=lim then return 0 end; " +
            "redis.call('ZADD',k,now,member); " +
            "redis.call('EXPIRE',k,tonumber(ARGV[5])); " +
            "return 1";

    public GatewayApplication(
            ReactiveStringRedisTemplate redis,
            MeterRegistry meters) {

        this.redis = redis;
        this.meters = meters;

        services.put("users",
                urls("USER_SERVICE_URLS", "http://localhost:8081"));

        services.put("products",
                urls("PRODUCT_SERVICE_URLS", "http://localhost:8082"));

        services.put("orders",
                urls("ORDER_SERVICE_URLS", "http://localhost:8083"));

        services.values().forEach(list ->
                list.forEach(u -> {
                    active.put(u, new AtomicInteger());
                    breakers.put(u, new Breaker());
                }));

        meters.gauge("gateway_requests_current",
                total, AtomicLong::doubleValue);
    }

    private static List<String> urls(String key, String fallback) {
        return Arrays.stream(
                System.getenv().getOrDefault(key, fallback).split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
    }

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    @Bean
    DefaultRedisScript<Long> slidingScript() {
        DefaultRedisScript<Long> s = new DefaultRedisScript<>();
        s.setScriptText(LUA);
        s.setResultType(Long.class);
        return s;
    }

    @RequestMapping("/api/{service}/**")
    public Mono<ResponseEntity<byte[]>> proxy(
            ServerWebExchange exchange,
            @PathVariable String service) {

        long start = System.nanoTime();

        total.incrementAndGet();

        meters.counter(
                "gateway_requests_total",
                "service", service
        ).increment();

        if (!services.containsKey(service)) {
            return Mono.just(ResponseEntity.notFound().build());
        }

        String user = Optional.ofNullable(
                exchange.getRequest().getHeaders()
                        .getFirst("X-User-Id"))
                .filter(s -> !s.isBlank())
                .orElse("anonymous");

        String ip = Optional.ofNullable(
                exchange.getRequest().getHeaders()
                        .getFirst("X-Forwarded-For"))
                .orElseGet(() ->
                        Objects.toString(
                                exchange.getRequest().getRemoteAddress(),
                                "unknown"));

        String path = exchange.getRequest()
                .getURI()
                .getRawPath()
                .replaceFirst("^/api/" + service, "/");

        return allowed("user:" + user, userMax)
                .flatMap(userOk ->
                        userOk
                                ? allowed("ip:" + ip, ipMax)
                                : Mono.just(false))
                .flatMap(ok -> {

                    if (!ok) {
                        blocked.incrementAndGet();

                        meters.counter(
                                "gateway_blocked_total",
                                "service", service
                        ).increment();

                        return Mono.just(
                                ResponseEntity.status(429)
                                        .body("{\"error\":\"rate limit exceeded\"}"
                                                .getBytes()));
                    }

                    String backend = select(service);

                    if (backend == null) {
                        failed.incrementAndGet();

                        return Mono.just(
                                ResponseEntity.status(503)
                                        .body("{\"error\":\"no healthy backend available\"}"
                                                .getBytes()));
                    }

                    Breaker breaker = breakers.get(backend);

                    if (!breaker.permit()) {
                        failed.incrementAndGet();

                        return Mono.just(
                                ResponseEntity.status(503)
                                        .body("{\"error\":\"circuit breaker open\"}"
                                                .getBytes()));
                    }

                    active.get(backend).incrementAndGet();

                    return client
                            .method(exchange.getRequest().getMethod())
                            .uri(backend + path +
                                    (exchange.getRequest().getURI()
                                            .getRawQuery() == null
                                            ? ""
                                            : "?" + exchange.getRequest()
                                                    .getURI().getRawQuery()))
                            .headers(h -> {
                                h.addAll(exchange.getRequest().getHeaders());
                                h.remove("Host");
                            })
                            .body(exchange.getRequest().getBody(),
                                    byte[].class)
                            .retrieve()
                            .toEntity(byte[].class)

                            .map(r -> {
                                breaker.success();

                                return ResponseEntity
                                        .status(r.getStatusCode())
                                        .headers(filtered(r.getHeaders()))
                                        .body(r.getBody());
                            })

                            .onErrorResume(e -> {
                                breaker.failure();
                                failed.incrementAndGet();

                                return Mono.just(
                                        ResponseEntity.status(502)
                                                .body("{\"error\":\"backend unavailable\"}"
                                                        .getBytes()));
                            })

                            .doFinally(sig -> {
                                active.get(backend).decrementAndGet();

                                meters.timer(
                                        "gateway_request_duration",
                                        "service", service
                                ).record(Duration.ofNanos(
                                        System.nanoTime() - start));
                            });
                });
    }

    private HttpHeaders filtered(HttpHeaders in) {
        HttpHeaders h = new HttpHeaders();

        in.forEach((k, v) -> {
            if (!k.equalsIgnoreCase("transfer-encoding")
                    && !k.equalsIgnoreCase("content-length")) {
                h.put(k, v);
            }
        });

        return h;
    }

    // FIXED: Redis script arguments are passed as one List.
    private Mono<Boolean> allowed(String key, int limit) {

        long now = System.currentTimeMillis();

        String member = now + ":" + UUID.randomUUID();

        List<String> keys = List.of("rate:" + key);

        List<String> args = List.of(
                String.valueOf(now),
                String.valueOf(now - window * 1000L),
                String.valueOf(limit),
                member,
                String.valueOf(window + 5)
        );

        return redis.execute(slidingScript(), keys, args)
                .next()
                .map(v -> v == 1L)
                .onErrorReturn(false);
    }

    private String select(String service) {

        List<String> candidates = services.get(service);

        List<String> healthy = candidates.stream()
                .filter(u -> breakers.get(u).isAvailable())
                .toList();

        if (healthy.isEmpty()) {
            return null;
        }

        if (strategy.equalsIgnoreCase("LEAST_ACTIVE")) {
            return healthy.stream()
                    .min(Comparator.comparingInt(
                            u -> active.get(u).get()))
                    .orElse(null);
        }

        int i = Math.floorMod(
                rr.computeIfAbsent(service,
                        k -> new AtomicInteger())
                        .getAndIncrement(),
                healthy.size());

        return healthy.get(i);
    }

    @GetMapping("/api/metrics/snapshot")
    public Map<String, Object> snapshot() {

        Map<String, Object> health = new LinkedHashMap<>();

        services.forEach((name, urls) ->
                health.put(name,
                        urls.stream()
                                .map(u -> Map.of(
                                        "url", u,
                                        "active", active.get(u).get(),
                                        "circuit", breakers.get(u).state()))
                                .toList()));

        return Map.of(
                "totalRequests", total.get(),
                "blockedRequests", blocked.get(),
                "failedRequests", failed.get(),
                "backends", health,
                "strategy", strategy
        );
    }

    @GetMapping("/api/gateway/health")
    public Map<String, String> health() {
        return Map.of(
                "status", "UP",
                "strategy", strategy
        );
    }

    private static class Breaker {

        private int failures = 0;
        private long openedAt = 0;
        private boolean half = false;

        synchronized boolean permit() {
            if (openedAt == 0) {
                return true;
            }

            if (System.currentTimeMillis() - openedAt > 10000) {
                half = true;
                return true;
            }

            return false;
        }

        synchronized boolean isAvailable() {
            return openedAt == 0
                    || System.currentTimeMillis() - openedAt > 10000;
        }

        synchronized void success() {
            failures = 0;
            openedAt = 0;
            half = false;
        }

        synchronized void failure() {
            if (++failures >= 3) {
                openedAt = System.currentTimeMillis();
                half = false;
            }
        }

        synchronized String state() {
            if (openedAt == 0) {
                return "CLOSED";
            }

            return System.currentTimeMillis() - openedAt > 10000
                    ? "HALF_OPEN"
                    : "OPEN";
        }
    }
}