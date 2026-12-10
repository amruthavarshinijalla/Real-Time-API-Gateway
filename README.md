# Real-Time API Gateway with Load Balancing, Rate Limiting and Monitoring

A centralized API Gateway built using **Java, Spring Boot, Redis, Docker, and monitoring tools**. It routes client requests to backend microservices while providing load balancing, rate limiting, circuit breaker protection, and monitoring.

## Live Project

- **Live Homepage:** https://api-gateway-toex.onrender.com/
- **GitHub Repository:** https://github.com/amruthavarshinijalla/Real-Time-API-Gateway
- **Monitoring Dashboard:** https://api-gateway-dashboard-hjj1.onrender.com

## Project Overview

The Real-Time API Gateway acts as a single entry point between clients and multiple backend microservices.

Instead of communicating directly with different services, clients send requests to the API Gateway. The gateway forwards requests to the appropriate backend service and returns the response.

The system also manages traffic, handles service failures, and provides monitoring information.

## Key Features

### 1. Load Balancing
- Distributes incoming requests across multiple backend instances.
- Supports Round Robin and Least Active strategies.
- Helps distribute traffic between service instances.

### 2. Rate Limiting
- Uses Redis to track incoming requests.
- Implements a sliding-window rate-limiting approach.
- User request limit: 20 requests per 60 seconds.
- IP request limit: 40 requests per 60 seconds.
- Returns HTTP 429 when the configured limit is exceeded.

### 3. Circuit Breaker
- Monitors backend service failures.
- Opens the circuit after 3 consecutive failures.
- Keeps the circuit open for 10 seconds.
- Uses CLOSED, OPEN, and HALF_OPEN states.
- Helps prevent repeated requests to unavailable services.

### 4. API Monitoring
- Tracks incoming requests and blocked requests.
- Provides gateway metrics.
- Exposes Prometheus-compatible metrics.
- Uses Grafana for local monitoring dashboards.

### 5. Web Dashboard
- Provides a simple interface to access the APIs.
- Displays gateway-related information.
- Connects to the deployed API Gateway.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot | REST APIs and gateway application |
| Maven | Build and dependency management |
| Redis | Rate limiting and request tracking |
| Docker | Containerization |
| Docker Compose | Multi-container orchestration |
| Prometheus | Metrics collection |
| Grafana | Metrics visualization |
| HTML, CSS, JavaScript | Dashboard interface |
| Nginx | Dashboard web server and API proxy |
| Render | Cloud deployment |
| Git & GitHub | Version control and source code hosting |

## System Architecture

```text
                  CLIENT
                    |
                    v
             API GATEWAY
                    |
       +------------+------------+
       |            |            |
       v            v            v
   USERS API    PRODUCTS API   ORDERS API
       |            |            |
       v            v            v
  User Service  Product       Order
  Instance 1    Service       Service
       |
       v
  User Service
  Instance 2

       |
       v
     REDIS
  Rate Limiting

       |
       v
   MONITORING
       |
       +------ Prometheus
       |
       +------ Grafana
```

## API Endpoints

All deployed APIs are accessed through the API Gateway.

| API | Live Endpoint |
|---|---|
| Gateway Homepage | https://api-gateway-toex.onrender.com/ |
| Gateway Health | https://api-gateway-toex.onrender.com/api/gateway/health |
| Users API | https://api-gateway-toex.onrender.com/api/users |
| Products API | https://api-gateway-toex.onrender.com/api/products |
| Orders API | https://api-gateway-toex.onrender.com/api/orders |
| Metrics Snapshot | https://api-gateway-toex.onrender.com/api/metrics/snapshot |

### Backend Health Endpoints

| Service | Health Endpoint |
|---|---|
| User Service 1 | https://user-service-cvts.onrender.com/health |
| User Service 2 | https://user-service-2-suoi.onrender.com/health |
| Product Service | https://product-service-i419.onrender.com/health |
| Order Service | https://order-service-fmvu.onrender.com/health |

## Running the Project Locally

### Prerequisites

Install the following:

- Java 21
- Docker Desktop
- Git
- Maven (if building outside the Docker workflow)

### Step 1: Clone the Repository

```bash
git clone https://github.com/amruthavarshinijalla/Real-Time-API-Gateway.git
```

### Step 2: Open the Project Folder

```bash
cd Real-Time-API-Gateway
```

### Step 3: Start the Containers

```bash
docker compose up -d --build
```

### Step 4: Check Running Containers

```bash
docker compose ps
```

### Step 5: Open the Local Services

| Component | Local URL |
|---|---|
| API Gateway | http://localhost:8085/ |
| Users API | http://localhost:8085/api/users |
| Products API | http://localhost:8085/api/products |
| Orders API | http://localhost:8085/api/orders |
| Dashboard | http://localhost:5173 |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 |

### Step 6: Stop the Containers

```bash
docker compose down
```

## Monitoring

The project uses Prometheus and Grafana for local monitoring.

- **Prometheus:** http://localhost:9090
- **Prometheus Targets:** http://localhost:9090/targets
- **Grafana:** http://localhost:3000

The Grafana dashboard is named **Real-Time API Gateway Monitoring**.

It includes panels for:
- Total requests
- Blocked requests
- Requests per second
- Target health

**Note:** Prometheus and Grafana are configured for local Docker deployment. They are not part of the public Render deployment.

## Testing the Project

The following functionality can be tested:

1. Send requests to the Users API and observe responses from different user-service instances.
2. Send requests to the Products and Orders APIs.
3. Test rate limiting by sending requests beyond the configured limits.
4. Test circuit breaker behavior when a backend service becomes unavailable.
5. Check gateway health and metrics endpoints.
6. View monitoring information in the local Grafana dashboard.

## Deployment

The application is deployed using Render.

The deployment includes:
- API Gateway
- User Service 1
- User Service 2
- Product Service
- Order Service
- Redis-compatible Valkey service
- Custom Dashboard

The application uses Render's free instances. Services may spin down after inactivity, so the first request can take additional time to respond.

## Project Structure

```text
Real-Time-API-Gateway/
│
├── gateway/
│   └── src/
│       └── main/
│           └── java/
│               └── dev/
│                   └── gatewaydemo/
│                       └── gateway/
│                           ├── GatewayApplication.java
│                           └── HomeController.java
│
├── user-service/
├── user-service-2/
├── product-service/
├── order-service/
├── dashboard/
│
├── prometheus/
├── grafana/
│
├── docker-compose.yml
├── README.md
└── .gitignore
```

## Learning Outcomes

Through this project, I gained practical experience with:

- Developing REST APIs using Java and Spring Boot.
- Understanding API Gateway architecture.
- Implementing load-balancing strategies.
- Using Redis for rate limiting.
- Understanding circuit breaker patterns.
- Containerizing microservices using Docker.
- Managing multiple services with Docker Compose.
- Monitoring application metrics using Prometheus and Grafana.
- Deploying backend services using Render.
- Managing source code using Git and GitHub.

## Author

**Project:** Real-Time API Gateway with Load Balancing, Rate Limiting and Monitoring

**GitHub:** https://github.com/amruthavarshinijalla/Real-Time-API-Gateway

---

⭐ If you find this project useful, feel free to explore the repository.
