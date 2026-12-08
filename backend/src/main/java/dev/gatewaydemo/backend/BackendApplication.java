package dev.gatewaydemo.backend;

import java.time.Instant;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

@SpringBootApplication
@RestController
public class BackendApplication {
    private final String service = System.getenv().getOrDefault("SERVICE_NAME", "demo");
    public static void main(String[] args) { SpringApplication.run(BackendApplication.class, args); }

    @GetMapping("/**")
    public Map<String, Object> get(HttpServletRequest request) {
        return Map.of("service", service, "message", "Response from " + service + " service", "path", request.getRequestURI(), "timestamp", Instant.now().toString());
    }
    @GetMapping("/health") public Map<String, String> health() { return Map.of("status", "UP", "service", service); }
    @PostMapping("/**") public Map<String,Object> post(@RequestBody(required=false) Map<String,Object> body) {
        return Map.of("service", service, "received", body == null ? Map.of() : body, "timestamp", Instant.now().toString());
    }
}
