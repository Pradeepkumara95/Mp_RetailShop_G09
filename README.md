# LuxeRetail Global Flash Sale — 5 Microservices on AWS (`Mp_RetailShop_G09`)

Case Study 4 implementation using **Java 17 + Spring Boot 3.2**, **Spring Cloud Netflix Eureka (Discovery Server + 5 Discovery Client Microservices)**, **AWS**, and **GitHub Actions DevSecOps**.

## Architecture Components

* **`eureka-server` (`:8761`)**: Spring Cloud Netflix Eureka Discovery Server (`@EnableEurekaServer`).
* **5 Eureka Discovery Client Microservices:**
  1. **`inventory-service` (`:8081`)**: Flash-sale Sri Lankan rice stock management (`RICE-KEERI-01`, `RICE-NADU-02`, `RICE-KEKULU-03`).
  2. **`order-service` (`:8080`)**: Checkout orchestrator calling the other 4 microservices via `@LoadBalanced RestTemplate` (Eureka discovery) + **Amazon SQS** decoupling.
  3. **`payment-service` (`:8082`)**: Flash-sale payment authorization (`POST /api/payments/charge`, `GET /api/payments`).
  4. **`notification-service` (`:8083`)**: Customer order confirmation logs (`POST /api/notifications/send`, `GET /api/notifications`).
  5. **`delivery-service` (`:8084`)**: Flash-sale dispatch scheduling (`POST /api/deliveries/schedule`, `GET /api/deliveries`).
* **`static-web/index.html`**: Simple storefront UI for **Amazon S3 + CloudFront CDN**.
* **`scripts/start-local.ps1` & `scripts/stop-local.ps1`**: 1-command start/stop helpers for all 6 Spring Boot processes.
* **`.github/workflows/devsecops.yml`**: Automated Maven build & tests, SonarCloud Quality Gate, Trivy scan, and AWS OIDC deploy.
* **`infra/`**: AWS IAM OIDC & RBAC policies, S3 Hot/Cool/Archive lifecycle policy, and CloudWatch dashboard JSON.
* **`docs/TEAM-AWS-GUIDE.md`**: Step-by-step AWS setup and 5-member report guide.

## Team Division (5 Members / 5 Devices)

| Member | Microservice & Cloud Focus Area | Weight | Git Branch |
| :--- | :--- | :---: | :--- |
| Member 1 | Java 5-Microservice Architecture (`eureka-server` + 5 clients) & AWS Compute + CloudFront | 25% | `feat/api-architecture` |
| Member 2 | DevSecOps CI/CD (Maven, SonarCloud, Trivy, AWS Deploy) | 25% | `feat/devsecops-cicd` |
| Member 3 | Security, AWS IAM (RBAC), Secrets Manager & Shared Responsibility | 20% | `feat/security-iam` |
| Member 4 | Data Management & Resilience (RDS, SQS, S3 Lifecycle, RTO/RPO) | 15% | `feat/data-resilience` |
| Member 5 | Cloud FinOps & Observability (CloudWatch, Budgets, Tags, Auto-Scaling) | 15% | `feat/finops-monitoring` |

## Quick Local Run & Tests

```powershell
# Run all unit & integration tests across Eureka + 5 microservices
.\mvnw.cmd clean test

# Start Eureka + all 5 microservices in one command:
.\scripts\start-local.ps1

# Stop all 6 local processes:
.\scripts\stop-local.ps1
```
