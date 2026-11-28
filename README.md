# 🎯 Digital Asset Marketplace

A **Service-Oriented Architecture (SOA)** based digital asset marketplace built with **7 Spring Boot microservices** + **React/Vite frontend**, deployed on **AWS EC2 + RDS** using **Docker + Terraform**.

[![Java](https://img.shields.io/badge/Java-21-orange)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-green)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18-blue)](https://react.dev/)
[![Docker](https://img.shields.io/badge/Docker-Compose-blue)](https://docs.docker.com/compose/)
[![Terraform](https://img.shields.io/badge/Terraform-IaC-purple)](https://www.terraform.io/)
[![AWS](https://img.shields.io/badge/AWS-EC2%20%2B%20RDS-orange)](https://aws.amazon.com/)

---

## 📐 Architecture

```
                        ┌─────────────────────────────────────────┐
                        │           AWS EC2 Instance               │
                        │                                          │
  Browser ──────────────►  Frontend (React/Nginx) :3000           │
                        │         │                                │
                        │         ▼                                │
                        │  API Gateway :8000  ◄──── JWT Auth      │
                        │         │                                │
                        │         ▼                                │
                        │  Eureka Server :9000 (Service Registry)  │
                        │    │        │        │        │          │
                        │    ▼        ▼        ▼        ▼          │
                        │  Auth    Asset    Rights   Order         │
                        │  :8001   :8002    :8003    :8004         │
                        │                              │           │
                        │                    Delivery :8005        │
                        └──────────────┬──────────────────────────┘
                                       │
                        ┌──────────────▼──────────────┐
                        │       AWS RDS PostgreSQL      │
                        │  authdb | assetdb | rightsdb | orderdb  │
                        └──────────────────────────────┘
```

---

## 🧩 Microservices

| Service | Port | Responsibility |
|---------|------|----------------|
| `eureka-server` | 9000 | Service registry & discovery |
| `api-gateway` | 8000 | JWT validation, routing, CORS |
| `auth-service` | 8001 | Login, register, user management |
| `asset-catalog-service` | 8002 | CRUD digital assets |
| `rights-licensing-service` | 8003 | Rights terms, license issuance |
| `order-service` | 8004 | Place, confirm, cancel orders |
| `delivery-service` | 8005 | HMAC-signed secure download tokens |

---

## ✨ New Feature — HMAC Secure Delivery

An innovative **time-limited cryptographic delivery token** system integrated across 3 microservices:

1. **Order Service** → buyer confirms purchase → triggers license issuance
2. **Rights & Licensing Service** → auto-assigns rights terms, issues license
3. **Delivery Service** → generates an HMAC-SHA256 signed download token (expires in 1 hour)

This ensures digital assets can only be downloaded by licensed buyers with valid, non-forgeable tokens — a domain-relevant security feature unique to digital asset marketplaces.

---

## 👤 Roles & Demo Credentials

| Role | Capabilities |
|------|-------------|
| **ADMIN** | Manage users, delete any asset, view all orders |
| **CREATOR** | Upload & manage own assets, view own licenses |
| **BUYER** | Browse assets, place orders, download after purchase |

**Admin login:** `admin` / `Admin@1234`

---

## 🚀 Quick Start (Local Development)

### Prerequisites
- Java 21 (JDK)
- Node.js 20+
- PostgreSQL (pgAdmin on port 5433)
- Spring Tool Suite 4 (STS4) or IntelliJ

### 1. Database Setup
Create these databases in pgAdmin:
```sql
CREATE DATABASE authdb;
CREATE DATABASE assetdb;
CREATE DATABASE rightsdb;
CREATE DATABASE orderdb;
```

### 2. Start Backend Services (STS4)
Start all 7 services in this order:
1. `eureka-server`
2. `api-gateway`
3. `auth-service`
4. `asset-catalog-service`
5. `rights-licensing-service`
6. `order-service`
7. `delivery-service`

### 3. Start Frontend
```bash
cd frontend
npm install
npm run dev
```

Frontend runs at → **http://localhost:3000**

---

## ☁️ AWS Deployment (EC2 + RDS + Docker)

### Prerequisites
- [AWS CLI](https://aws.amazon.com/cli/) installed & configured (`aws configure`)
- [Terraform](https://developer.hashicorp.com/terraform/downloads) installed
- [Docker Desktop](https://www.docker.com/products/docker-desktop/) installed
- Docker Hub account

### Step 1 — Build JAR files (run in STS4 or terminal)
```bash
# From project root – run for each service:
./mvnw clean package -pl eureka-server -DskipTests
./mvnw clean package -pl api-gateway -DskipTests
./mvnw clean package -pl auth-service -DskipTests
./mvnw clean package -pl asset-catalog-service -DskipTests
./mvnw clean package -pl rights-licensing-service -DskipTests
./mvnw clean package -pl order-service -DskipTests
./mvnw clean package -pl delivery-service -DskipTests
```

### Step 2 — Build & Push Docker Images
```bash
# Set your Docker Hub username
export DOCKER_USERNAME=your-dockerhub-username

# Build and push all images
docker build -t $DOCKER_USERNAME/eureka-server:latest ./eureka-server
docker build -t $DOCKER_USERNAME/api-gateway:latest ./api-gateway
docker build -t $DOCKER_USERNAME/auth-service:latest ./auth-service
docker build -t $DOCKER_USERNAME/asset-catalog-service:latest ./asset-catalog-service
docker build -t $DOCKER_USERNAME/rights-licensing-service:latest ./rights-licensing-service
docker build -t $DOCKER_USERNAME/order-service:latest ./order-service
docker build -t $DOCKER_USERNAME/delivery-service:latest ./delivery-service
docker build -t $DOCKER_USERNAME/frontend:latest ./frontend

# Push to Docker Hub
docker push $DOCKER_USERNAME/eureka-server:latest
docker push $DOCKER_USERNAME/api-gateway:latest
docker push $DOCKER_USERNAME/auth-service:latest
docker push $DOCKER_USERNAME/asset-catalog-service:latest
docker push $DOCKER_USERNAME/rights-licensing-service:latest
docker push $DOCKER_USERNAME/order-service:latest
docker push $DOCKER_USERNAME/delivery-service:latest
docker push $DOCKER_USERNAME/frontend:latest
```

### Step 3 — Provision AWS with Terraform
```bash
cd infrastructure

# Copy and fill in your values
cp terraform.tfvars.example terraform.tfvars
# Edit terraform.tfvars with your credentials

# Initialize Terraform
terraform init

# Preview resources to be created
terraform plan

# Create EC2 + RDS on AWS (~5 minutes)
terraform apply
```

After apply, Terraform prints:
```
ec2_public_ip  = "54.123.45.67"
rds_endpoint   = "digital-asset-marketplace.xxxxx.rds.amazonaws.com"
frontend_url   = "http://54.123.45.67:3000"
ssh_command    = "ssh -i ~/.ssh/id_rsa ubuntu@54.123.45.67"
```

### Step 4 — Wait for EC2 to Bootstrap (~3-5 minutes)
EC2 automatically:
- Installs Docker & Docker Compose
- Creates all 4 databases on RDS
- Pulls Docker images from Docker Hub
- Starts all 8 containers

### Step 5 — Access the App
| URL | Purpose |
|-----|---------|
| `http://<EC2_IP>:3000` | 🌐 Frontend |
| `http://<EC2_IP>:8000` | 🔌 API Gateway |
| `http://<EC2_IP>:9000` | 📋 Eureka Dashboard |

### Teardown (avoid AWS charges)
```bash
cd infrastructure
terraform destroy
```

---

## 🧪 Running Tests

### Unit Tests
```bash
./mvnw test -pl asset-catalog-service
```

### Integration Tests (uses H2 in-memory DB — no PostgreSQL needed)
```bash
./mvnw test -pl asset-catalog-service -Dspring.profiles.active=test
```

Tests are in `asset-catalog-service/src/test/java/`:
- `AssetServiceTest.java` — unit tests with Mockito
- `AssetServiceIntegrationTest.java` — integration tests with H2

---

## 📡 Key API Endpoints

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/register` | None | Register user |
| POST | `/api/auth/login` | None | Login → returns JWT |
| GET | `/api/assets` | JWT | List all assets |
| POST | `/api/assets` | CREATOR/ADMIN | Create asset |
| DELETE | `/api/assets/{id}` | CREATOR/ADMIN | Delete asset |
| POST | `/api/orders` | BUYER | Place order |
| PUT | `/api/orders/{id}/confirm` | BUYER | Confirm order |
| GET | `/api/licenses` | JWT | Get my licenses |
| GET | `/api/delivery/download/{licenseId}` | BUYER | Get signed download token |

---

## 🏗️ Infrastructure (Terraform)

Located in `infrastructure/`:

| File | Purpose |
|------|---------|
| `main.tf` | VPC, subnets, EC2, RDS, security groups |
| `variables.tf` | All configurable variables |
| `outputs.tf` | EC2 IP, RDS endpoint, URLs after apply |
| `userdata.sh.tpl` | EC2 bootstrap script (auto-installs Docker, starts containers) |
| `terraform.tfvars.example` | Template — copy to `terraform.tfvars` and fill values |

---

## 📁 Project Structure

```
digital-asset-marketplace/
├── eureka-server/          # Service registry
├── api-gateway/            # JWT gateway
├── auth-service/           # Authentication
├── asset-catalog-service/  # Asset management + tests
├── rights-licensing-service/ # Licensing + HMAC delivery
├── order-service/          # Order workflow
├── delivery-service/       # Secure download tokens
├── frontend/               # React/Vite UI
│   ├── Dockerfile
│   └── nginx.conf
├── infrastructure/         # Terraform IaC
│   ├── main.tf
│   ├── variables.tf
│   ├── outputs.tf
│   ├── userdata.sh.tpl
│   └── terraform.tfvars.example
├── docker-compose.yml      # EC2 container orchestration
├── .env.example            # Environment template
└── README.md
```

---

## 👨‍💻 Individual Contributions

- **Microservices Architecture** — 7 Spring Boot services with Eureka service discovery
- **API Gateway** — JWT token validation, header injection, CORS handling
- **HMAC Delivery System** — Cryptographically signed, time-limited download tokens
- **Full-Stack Integration** — React frontend with role-based routing (ADMIN/CREATOR/BUYER)
- **Cloud Infrastructure** — Terraform IaC provisioning AWS EC2 + RDS PostgreSQL
- **Docker Containerization** — 8 Docker containers orchestrated with Docker Compose
- **Testing** — Unit tests (Mockito) + Integration tests (H2 in-memory DB)
