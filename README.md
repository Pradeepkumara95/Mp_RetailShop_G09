# LuxeRetail Global Flash Sale — AWS Microservices & DevSecOps

Case Study 4 implementation using **Java 17 + Spring Boot 3.2**, **Spring Cloud Netflix Eureka (Discovery Server & Clients)**, **AWS**, and **GitHub Actions DevSecOps**.

## Architecture Components

* **`eureka-server` (`:8761`)**: Spring Cloud Netflix Eureka Discovery Server (`@EnableEurekaServer`).
* **`inventory-service` (`:8081`)**: Eureka Discovery Client managing flash-sale product stock (`GET /api/inventory`, `POST /api/inventory/{id}/reserve`, `POST /api/inventory/{id}/restock`).
* **`order-service` (`:8080`)**: Eureka Discovery Client discovering `inventory-service` via `@LoadBalanced RestTemplate` and decoupling flash-sale orders to **Amazon SQS** (`POST /api/orders`, `GET /api/orders`, `GET /api/orders/discovery-status`).
* **`static-web/`**: Static storefront for **Amazon S3 + CloudFront CDN**.
* **`.github/workflows/devsecops.yml`**: Automated Maven build & tests, SonarCloud Quality Gate, Trivy security scan, and AWS OIDC deployment.
* **`infra/`**: AWS IAM OIDC & RBAC policies, S3 Hot/Cool/Archive lifecycle policy, and CloudWatch dashboard JSON.
* **`docs/TEAM-AWS-GUIDE.md`**: Step-by-step local run, AWS setup, and 5-member report guide.

## Team Division (5 Members / 5 Devices)

| Member | Focus Area | Weight | Git Branch |
| :--- | :--- | :---: | :--- |
| Member 1 | Java Microservices (Eureka + Inventory + Order) & AWS Compute + CloudFront | 25% | `feat/api-architecture` |
| Member 2 | DevSecOps CI/CD (Maven, SonarCloud, Trivy, AWS Deploy) | 25% | `feat/devsecops-cicd` |
| Member 3 | Security, AWS IAM (RBAC), Secrets Manager & Shared Responsibility | 20% | `feat/security-iam` |
| Member 4 | Data Management & Resilience (RDS, SQS, S3 Lifecycle, RTO/RPO) | 15% | `feat/data-resilience` |
| Member 5 | Cloud FinOps & Observability (CloudWatch, Budgets, Tags, Auto-Scaling) | 15% | `feat/finops-monitoring` |

## Quick Local Run & Tests

```powershell
# Run all unit & integration tests across all 3 services
.\mvnw.cmd clean test

# Or start all 3 microservices locally in 3 terminals:
.\mvnw.cmd -pl eureka-server spring-boot:run
.\mvnw.cmd -pl inventory-service spring-boot:run
.\mvnw.cmd -pl order-service spring-boot:run
```
