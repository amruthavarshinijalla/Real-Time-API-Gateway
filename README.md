# 🚀 Real-Time API Gateway with Load Balancing, Rate Limiting and Monitoring

A Java-based Real-Time API Gateway built using Spring Boot, Redis, Docker, and microservices architecture. The project provides centralized API routing, load balancing, distributed rate limiting, circuit breaker protection, and real-time monitoring through an interactive dashboard.

## 🌟 Project Overview

The Real-Time API Gateway acts as a single entry point between clients and multiple backend microservices.

It intelligently routes incoming requests, distributes traffic across backend instances, prevents excessive API requests, and monitors backend health.

The project also includes an interactive monitoring dashboard to visualize gateway metrics, inspect backend services, simulate traffic, and test APIs.

## ✨ Key Features

### 1. API Gateway
- Centralized entry point for all backend services.
- Routes requests to Users, Products, and Orders services.
- Handles communication between clients and backend microservices.

### 2. Load Balancing
- Supports Round Robin load balancing.
- Distributes incoming requests across multiple backend instances.
- Supports Least Active strategy.
- Improves request distribution and service availability.

### 3. Rate Limiting
- Implements Redis-based sliding-window rate limiting.
- User-based request limit: 20 requests per 60 seconds.
- IP-based request limit: 40 requests per 60 seconds.
- Returns HTTP 429 when the configured limit is exceeded.

### 4. Circuit Breaker
- Protects the gateway from continuously calling failing services.
- Uses three circuit states:
  - CLOSED – Normal operation.
  - OPEN – Temporarily blocks requests after repeated failures.
  - HALF_OPEN – Checks whether the backend has recovered.
- Configured failure threshold: 3 failures.
- Configured recovery interval: 10 seconds.

### 5. Interactive Monitoring Dashboard
The dashboard provides:

- Total request statistics.
- Blocked request statistics.
- Failed request statistics.
- Load balancing strategy information.
- Backend service health and circuit breaker status.
- Traffic analytics visualization.
- API Testing Console for Users, Products, and Orders APIs.
- Traffic simulation using demo requests.
- Automatic metrics refresh every 2 seconds.

### 6. Monitoring and Observability
- Prometheus for metrics collection.
- Grafana for monitoring dashboards.
- Gateway health endpoint.
- Backend health information.
- Request and rate-limiting metrics.

**Note:** Prometheus and Grafana are configured for local monitoring. The custom interactive dashboard is separately deployed on Render.

## 🛠️ Tech Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 21 |
| Backend Framework | Spring Boot |
| API Architecture | Microservices |
| Database / Cache | Redis |
| Load Balancing | Round Robin, Least Active |
| Rate Limiting | Redis Sliding Window |
| Fault Tolerance | Circuit Breaker |
| Frontend | React, Vite, HTML, CSS, JavaScript |
| UI Icons | Lucide React |
| Containerization | Docker, Docker Compose |
| Monitoring | Prometheus, Grafana |
| Web Server | Nginx |
| Cloud Deployment | Render |
| Version Control | Git, GitHub |

## 🏗️ System Architecture

```text
                 CLIENT REQUESTS
                        |
                        v
               +------------------+
               |   API GATEWAY    |
               |   Spring Boot    |
               +------------------+
                        |
             +----------+----------+
             |          |          |
             v          v          v
        Rate Limit  Load Balance  Circuit Breaker
             |          |          |
             +----------+----------+
                        |
                        v
                 BACKEND SERVICES
                        |
          +-------------+-------------+
          |             |             |
          v             v             v
      Users API     Products API   Orders API
          |
    +-----+------+
    |            |
    v            v
 Users        Users
 Instance 1   Instance 2

          |
          v
      REDIS CACHE

          |
          v
   METRICS COLLECTION
          |
     +----+-----+
     |          |
     v          v
 Prometheus   Dashboard
     |
     v
  Grafana
```

## 🌐 Live Deployment

**Main API Gateway:**

https://api-gateway-toex.onrender.com/

**Interactive Dashboard:**

https://api-gateway-dashboard-hjj1.onrender.com/

### Live API Endpoints

| Service | Endpoint |
|---|---|
| Gateway Health | https://api-gateway-toex.onrender.com/api/gateway/health |
| Users API | https://api-gateway-toex.onrender.com/api/users |
| Products API | https://api-gateway-toex.onrender.com/api/products |
| Orders API | https://api-gateway-toex.onrender.com/api/orders |
| Metrics Snapshot | https://api-gateway-toex.onrender.com/api/metrics/snapshot |

**Note:** Render free-tier services may take some time to respond after periods of inactivity.

## 📊 Dashboard

The interactive dashboard provides a centralized view of gateway activity.

### Dashboard Capabilities

- Monitor incoming API requests.
- View blocked and failed requests.
- Track backend service circuit breaker states.
- Analyze traffic trends.
- Send test requests to different APIs.
- Simulate traffic to observe rate-limiting behavior.
- View gateway configuration information.

## ⚙️ Local Installation and Setup

### Prerequisites

Install the following tools:

- Java 21
- Docker Desktop
- Git
- A code editor such as Visual Studio Code

### Step 1: Clone the Repository

```bash
git clone https://github.com/amruthavarshinijalla/Real-Time-API-Gateway.git
```

### Step 2: Navigate to the Project

```bash
cd Real-Time-API-Gateway
```

### Step 3: Start Docker Services

```bash
docker compose up -d --build
```

This command builds the required images and starts the services.

### Step 4: Verify Containers

```bash
docker compose ps
```

### Step 5: Open the Application

| Component | Local URL |
|---|---|
| Gateway Homepage | http://localhost:8085/ |
| Gateway Health | http://localhost:8085/api/gateway/health |
| Users API | http://localhost:8085/api/users |
| Products API | http://localhost:8085/api/products |
| Orders API | http://localhost:8085/api/orders |
| Dashboard | http://localhost:5173 |
| Prometheus | http://localhost:9090 |
| Prometheus Targets | http://localhost:9090/targets |
| Grafana | http://localhost:3000 |

### Step 6: Stop Services

```bash
docker compose down
```

## 🧪 Testing

The following scenarios can be tested:

| Test Case | Expected Result |
|---|---|
| Gateway health check | Gateway reports UP |
| Users API request | Users service returns JSON |
| Products API request | Products service returns JSON |
| Orders API request | Orders service returns JSON |
| Load balancing | Requests distributed between user instances |
| Rate limiting | Excess requests receive HTTP 429 |
| Circuit breaker | Circuit state changes after repeated failures |
| Backend recovery | Circuit returns to CLOSED after recovery |
| Dashboard monitoring | Gateway metrics and backend states displayed |

## 📁 Project Structure

```text
Real-Time-API-Gateway/
│
├── gateway/
│   └── src/
│       └── main/
│           └── java/
│               └── dev/gatewaydemo/gateway/
│
├── user-service/
│
├── user-service-2/
│
├── product-service/
│
├── order-service/
│
├── dashboard/
│   ├── src/
│   │   ├── main.jsx
│   │   └── style.css
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── index.html
│   └── package.json
│
├── prometheus/
│
├── grafana/
│
├── docker-compose.yml
└── README.md
```

## ☁️ Deployment

The application is deployed using Render.

The deployment consists of:

- API Gateway service.
- Users service instance 1.
- Users service instance 2.
- Products service.
- Orders service.
- Redis-compatible Valkey service.
- Interactive Dashboard service.

Docker is used to containerize the application components.

The custom dashboard communicates with the deployed API Gateway through Nginx proxy configuration.

## 🎯 Learning Outcomes

Through this project, I gained practical experience in:

- Building REST APIs using Java and Spring Boot.
- Understanding microservices architecture.
- Implementing API Gateway routing.
- Applying load balancing strategies.
- Implementing Redis-based rate limiting.
- Understanding circuit breaker patterns.
- Containerizing applications using Docker.
- Monitoring application metrics using Prometheus and Grafana.
- Developing an interactive React dashboard.
- Deploying backend services and frontend applications using Render.
- Managing source code using Git and GitHub.

## 🔮 Future Enhancements

- JWT-based authentication and authorization.
- Swagger/OpenAPI documentation.
- Automated unit and integration testing.
- GitHub Actions CI/CD pipeline.
- Advanced traffic analytics.
- More detailed service-level monitoring.

## 👩‍💻 Author

**Amrutha Varshini Jalla**

GitHub: https://github.com/amruthavarshinijalla

---

⭐ If you find this project interesting, consider giving the repository a star!
