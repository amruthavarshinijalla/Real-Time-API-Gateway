# Real-Time API Gateway with Live Dashboard

A runnable learning project built with Java 21, Spring Boot WebFlux, Redis, React, Docker Compose, Prometheus, Grafana and k6.

## What is included
- Reverse-proxy routes: `/api/users/**`, `/api/products/**`, `/api/orders/**`
- Redis-backed atomic sliding-window limits (per `X-User-Id` and per client IP)
- Round-robin / least-active backend selection (configurable)
- Backend health checks and circuit-breaker behavior (open after repeated failures, then probe)
- Micrometer/Prometheus metrics and a live React dashboard
- Dashboard traffic-burst demo button
- Three sample backend services
- k6 load-test script

> This is an educational, single-gateway implementation. The default Docker setup runs one instance of each backend. The gateway supports multiple URLs per service via environment variables. The least-active strategy is process-local, not a globally coordinated cluster-wide algorithm. For production, add authentication, TLS, request-body limits, distributed circuit-breaker state if needed, secrets management, and stronger operational controls.

## Requirements for running later
- Docker Desktop (with Docker Compose)
- A browser

You do **not** need to install Java, Node.js, Redis, Prometheus or Grafana on your laptop; Docker runs them.

## Start
1. Extract this folder.
2. Open a terminal in the project folder.
3. Run: `docker compose up --build`
4. Open:
   - Dashboard: http://localhost:5173
   - Gateway health: http://localhost:8080/actuator/health
   - Prometheus: http://localhost:9090
   - Grafana: http://localhost:3000 (user: `admin`, password: `12345678`)
5. Try:
   - `curl -H 'X-User-Id: student-1' http://localhost:8080/api/products`
   - `curl http://localhost:8080/api/users`
   - `curl http://localhost:8080/api/orders`

Stop with `Ctrl+C`; remove containers with `docker compose down`. To also clear Redis data use `docker compose down -v`.

## Rate limits
Defaults: 20 requests per user per 60 seconds and 40 requests per IP per 60 seconds. Change `RATE_LIMIT_USER_MAX` and `RATE_LIMIT_IP_MAX` in `docker-compose.yml`. A rejected request receives HTTP 429 and a JSON response.

## Load balancing
Set `LOAD_BALANCING_STRATEGY=ROUND_ROBIN` or `LEAST_ACTIVE`. Configure comma-separated URLs using `USER_SERVICE_URLS`, `PRODUCT_SERVICE_URLS`, and `ORDER_SERVICE_URLS`. The sample compose file provides one instance of each service. To test multiple instances, add replicas with unique hostnames and list them in the matching environment variable.

## Metrics
The gateway exposes Prometheus metrics at `/actuator/prometheus` and a dashboard snapshot at `/api/metrics/snapshot`. Grafana is preconfigured with the Prometheus datasource. Import or create dashboards using metrics such as `gateway_requests_total`, `gateway_blocked_total`, and `gateway_request_duration_seconds`.

## k6 test
Install k6 on the host, start the compose stack, then run:
`k6 run load-test/gateway.js`

## Project structure
- `gateway/` Spring Boot gateway
- `backend/` reusable sample backend service
- `dashboard/` React + Vite dashboard
- `prometheus/` scrape configuration
- `grafana/` provisioning
- `load-test/` k6 script

## Important implementation notes
The sliding-window operation uses a Redis Lua script so pruning, counting, and adding a request happen atomically. The gateway records latency and outcomes with Micrometer. The circuit breaker is implemented per backend URL in-process and uses CLOSED/OPEN/HALF_OPEN states. Backend health checks run periodically. This project is intended as a foundation for learning and extension, not as a hardened public internet gateway.
