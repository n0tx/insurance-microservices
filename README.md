# Insurance Microservices (Quarkus + Kafka + Kong)

Event-Driven Microservices ecosystem processing insurance policies asynchronously via Apache Kafka. Built with **Quarkus**, **PostgreSQL**, **Kong API Gateway**, and **Docker**.

## 🏗️ Architecture Overview

The system consists of three main microservices communicating asynchronously:

![Bagan Arsitektur Insurance Microservices](./arsitektur.png)

1. **Policy Service (Producer):** Handles incoming policy creation requests, saves them to PostgreSQL, and publishes the `policy-approved` event to Kafka.
2. **Claim Service (Consumer 1):** Listens to `policy-approved` events and automatically generates initial claim records in its own database.
3. **Notification Service (Consumer 2):** Listens to the same event concurrently and simulates sending notifications (Email/SMS) to the customer.

All inbound HTTP traffic is routed securely through the **Kong API Gateway**.

---

## 🚀 Tech Stack

- **Framework:** [Quarkus](https://quarkus.io/) (Supersonic Subatomic Java)
- **Message Broker:** Apache Kafka & Zookeeper
- **Database:** PostgreSQL (with Hibernate ORM Panache)
- **API Gateway:** Kong
- **Containerization:** Docker & Docker Compose

---

## 🛠️ Quick Start (Docker Compose)

The entire ecosystem (Databases, Broker, Gateway, and 3 Microservices) can be spun up using a single command.

### Prerequisites
- Docker & Docker Compose installed
- JDK 17+ & Maven (for local debugging only)

### Running the Ecosystem
1. Clone the repository and navigate to the root directory.
2. Build and start all containers in the background:
   ```bash
   docker compose up -d
   ```
3. Wait for about 30 seconds for all services to be fully healthy (especially Kafka and Kong).
4. Configure **Kong API Gateway** routing and security by running these commands:
   ```bash
   # 1. Register Policy Service Route
   curl -s -X POST http://localhost:8001/services -d name=policy-service -d url=http://policy-service:8080/policies
   curl -s -X POST http://localhost:8001/services/policy-service/routes -d name=policy-route --data-urlencode "paths[]=/api/policies"
   
   # 2. Register Claim Service Route
   curl -s -X POST http://localhost:8001/services -d name=claim-service -d url=http://claim-service:8080/claims
   curl -s -X POST http://localhost:8001/services/claim-service/routes -d name=claim-route --data-urlencode "paths[]=/api/claims"
   
   # 3. Enable Key-Auth Security Plugin Globally
   curl -s -X POST http://localhost:8001/plugins -d name=key-auth
   
   # 4. Create Consumer & Generate API Key
   curl -s -X POST http://localhost:8001/consumers -d custom_id=mobile-app -d username=mobile-app
   curl -s -X POST http://localhost:8001/consumers/mobile-app/key-auth -d key=SECRET_MY_API_KEY_123
   ```

---

## 📡 API Endpoints & Testing

All external requests must go through the **Kong API Gateway (Port 8000)** and require the `apikey` header.

### 1. Create a New Policy
```bash
curl -s -X POST http://localhost:8000/api/policies \
  -H "apikey: SECRET_MY_API_KEY_123" \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "John Doe",
    "age": 30,
    "hasHighRiskDisease": false
  }'
```
**Expected Behavior:**
- Policy is created in `policy_db`
- Event is published to Kafka
- Terminal logs for `claim-service` and `notification-service` will show they processed the event concurrently.

### 2. Verify Asynchronous Events (Docker Logs)
To prove that Kafka routing and concurrency is working perfectly, observe the container logs:

Check **Policy Service** (Producer) logs:
```bash
docker compose logs policy-service | tail -n 10
```

Check **Claim Service** (Consumer 1) logs:
```bash
docker compose logs claim-service | tail -n 10
```

Check **Notification Service** (Consumer 2) logs:
```bash
docker compose logs notification-service | tail -n 10
```

Check **Kafka Broker** raw messages logic:
```bash
docker exec -it insurance-microservices-kafka-1 \
  kafka-console-consumer --bootstrap-server localhost:9092 \
  --topic policy-approved-events --from-beginning --timeout-ms 5000
```

### 3. Verify Policy Data
```bash
curl -s -X GET http://localhost:8000/api/policies \
  -H "apikey: SECRET_MY_API_KEY_123"
```

### 4. Verify Claim Data
```bash
curl -s -X GET http://localhost:8000/api/claims \
  -H "apikey: SECRET_MY_API_KEY_123"
```

---

## 🧹 Cleanup
To stop and remove all containers, networks, and database volumes:
```bash
docker compose down -v
```
