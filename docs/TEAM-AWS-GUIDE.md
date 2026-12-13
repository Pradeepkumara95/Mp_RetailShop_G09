# LuxeRetail Flash Sale — 5-Member AWS Implementation & Report Guide

## 1. System Architecture (Spring Eureka Server + 5 Discovery Client Microservices)

```mermaid
flowchart LR
    User["Global Shopper (< 2s Latency)"] --> CF["Amazon CloudFront + S3 (static-web/)"]
    User --> Order["order-service :8080"]
    Order -->|"Discovery"| Eureka["eureka-server :8761"]
    Inventory["inventory-service :8081"] -->|"Registers"| Eureka
    Payment["payment-service :8082"] -->|"Registers"| Eureka
    Notification["notification-service :8083"] -->|"Registers"| Eureka
    Delivery["delivery-service :8084"] -->|"Registers"| Eureka
    Order -->|"@LoadBalanced REST"| Inventory
    Order -->|"@LoadBalanced REST"| Payment
    Order -->|"@LoadBalanced REST"| Delivery
    Order -->|"@LoadBalanced REST"| Notification
    Order -->|"Async Decoupling"| SQS["Amazon SQS (luxeretail-flashsale-orders)"]
    Order --> RDS["Amazon RDS PostgreSQL / H2"]
    Secrets["AWS Secrets Manager"] -.->|"DB Credentials"| Order
    Order -.->|"Logs & Metrics"| CW["Amazon CloudWatch"]
```

---

## 2. Running Locally (For Testing & Screenshots)

Use the 1-command helper in PowerShell (Java 17 required; Maven Wrapper is included):

```powershell
.\scripts\start-local.ps1
```

Or run each in its own terminal (`eureka-server`, `inventory-service`, `order-service`, `payment-service`, `notification-service`, `delivery-service`):
```powershell
.\mvnw.cmd -pl eureka-server spring-boot:run
.\mvnw.cmd -pl inventory-service spring-boot:run
.\mvnw.cmd -pl payment-service spring-boot:run
.\mvnw.cmd -pl notification-service spring-boot:run
.\mvnw.cmd -pl delivery-service spring-boot:run
.\mvnw.cmd -pl order-service spring-boot:run
```

Verify Eureka Discovery live:
* Open `http://localhost:8761` in a browser $\rightarrow$ confirm all **5 microservices** (`INVENTORY-SERVICE`, `ORDER-SERVICE`, `PAYMENT-SERVICE`, `NOTIFICATION-SERVICE`, `DELIVERY-SERVICE`) appear under **Instances currently registered with Eureka**.
* Open `static-web/index.html` in a browser and click **Refresh Flash Sale Inventory**, **Check All 5 Services in Eureka**, and **Buy Now**.
* Stop all 6 local services anytime with `.\scripts\stop-local.ps1`.

---

## 3. Member-by-Member AWS Tasks & Report Points

### Member 1 — Java Microservices & AWS Compute (25%)
* **Implementation:** Deploy `eureka-server`, `inventory-service`, and `order-service` to AWS (e.g., **AWS Elastic Beanstalk** Java 17 platform or **EC2/ECS** running `docker-compose.yml`), and upload `static-web/index.html` to **S3 + CloudFront**.
* **Required Report Deliverable (PaaS vs VMs):** Compare **AWS Elastic Beanstalk / App Runner (PaaS)** vs **Amazon EC2 Auto Scaling (VMs)**—explain why PaaS reduces OS patching, speeds up zero-downtime rolling/blue-green deploys, and auto-scales Java REST APIs during 24-hour flash-sale spikes.

### Member 2 — DevSecOps CI/CD Automation (25%)
* **Implementation:** Workflow is ready at `.github/workflows/devsecops.yml` + `sonar-project.properties`.
* **Setup:** Create a free **SonarCloud** project for the GitHub repo, add `SONAR_TOKEN` secret plus `SONAR_ORGANIZATION` and `SONAR_PROJECT_KEY` variables in GitHub Repo Settings. Push to `main` to verify Maven tests, SonarCloud Quality Gate, Trivy security scan, and AWS deployment.
* **Evidence:** Screenshot green GitHub Actions workflow, SonarCloud Quality Gate, and Trivy scan table.

### Member 3 — Security, IAM & Secrets Management (20%)
* **Implementation:**
  * Create **5 IAM Users** (one per team member, least-privilege RBAC).
  * Configure GitHub OIDC using `infra/iam-github-oidc-trust-policy.json` and attach `infra/iam-app-runtime-policy.json` to the runtime role.
  * Store RDS database credentials in **AWS Secrets Manager** (`luxeretail/db-prod`) and inject `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` via environment configuration (never in Git).
* **Report Section:** Document the **AWS Shared Responsibility Model** (AWS secures physical hardware/hypervisor/managed services; LuxeRetail secures IAM policies, Secrets Manager rotation, Security Groups, and Spring Boot code).

### Member 4 — Data Management & Resilience (15%)
* **Implementation:**
  * Provision **Amazon SQS** queue `luxeretail-flashsale-orders` and set `AWS_SQS_QUEUE_URL` on `order-service` so checkout traffic is decoupled from fulfillment spikes.
  * Provision **Amazon RDS PostgreSQL** with automated daily snapshots + Multi-AZ (or read replica).
  * Create an **S3 Bucket** for order receipts/archives and apply `infra/s3-lifecycle-policy.json` (Standard **Hot** $\rightarrow$ Standard-IA **Cool** at 30 days $\rightarrow$ Glacier **Archive** at 90 days).
* **Report Section:** State clear **RTO** (e.g., `< 15 minutes` via Multi-AZ failover + Elastic Beanstalk auto-recovery) and **RPO** (e.g., `< 5 minutes` via RDS automated backups + transaction logs & SQS message durability).

### Member 5 — Cloud FinOps & Observability (15%)
* **Implementation:**
  * Import `infra/cloudwatch-dashboard.json` into **Amazon CloudWatch** + create a **CPU > 70% CloudWatch Alarm**.
  * Configure **AWS Budgets** with a monthly \$5–\$10 threshold alert at 80% forecast/actual.
  * Tag all AWS resources with `Project=LuxeRetail`, `Environment=FlashSale`, `Owner=GroupX`.
* **Required Report Deliverable (3 Cost-Control Rules):**
  1. **Auto-Scaling Metrics Rule:** Scale out when `CPUUtilization > 70%` or `RequestCountPerTarget > 1000`, and scale down to minimum capacity (or zero off-peak with App Runner/scheduled scaling) after the 24-hour flash sale.
  2. **AWS Budgets Alert Rule:** Trigger email/SNS notifications at 80% and 100% of monthly budget (\$10 cap) to prevent surprise flash-sale overruns.
  3. **Mandatory Resource Tagging Rule:** Require `Project`, `Environment`, and `Owner` tags on all EC2/RDS/S3/SQS resources to track cost per microservice in AWS Cost Explorer.
