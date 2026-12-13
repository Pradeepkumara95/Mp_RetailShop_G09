# LuxeRetail Global Flash Sale — AWS Microservice & DevSecOps Mini Project

Cloud Computing Case Study 4 implementation using **Java 17 + Spring Boot**, **AWS**, and **GitHub Actions DevSecOps**.

## Team Division (5 Members / 5 Devices)

| Member | Focus Area | Weight | Git Branch |
| :--- | :--- | :---: | :--- |
| Member 1 | Java Microservice & AWS Compute + CloudFront | 25% | `feat/api-architecture` |
| Member 2 | DevSecOps CI/CD (Maven, SonarCloud, Trivy, AWS Deploy) | 25% | `feat/devsecops-cicd` |
| Member 3 | Security, AWS IAM (RBAC), Secrets Manager & Shared Responsibility | 20% | `feat/security-iam` |
| Member 4 | Data Management & Resilience (RDS/DynamoDB, SQS, S3 Lifecycle, RTO/RPO) | 15% | `feat/data-resilience` |
| Member 5 | Cloud FinOps & Observability (CloudWatch, Budgets, Tags, Auto-Scaling) | 15% | `feat/finops-monitoring` |

## Repository Structure (Planned)

- `src/` — Spring Boot REST API (Inventory & Flash Sale Order endpoints + SQS + Actuator)
- `.github/workflows/` — Automated DevSecOps CI/CD pipeline
- `infra/` — AWS IAM policies, S3 lifecycle config, CloudWatch & setup guides
- `docs/` — Architecture diagrams, FinOps rules, RTO/RPO plan, and project report template
