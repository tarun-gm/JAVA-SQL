# Task 1 – Secure deployment design (AWS)

![architecture](architecture.png)  ·  vector version: `architecture.svg`

## Network layout (one VPC, two Availability Zones)
| Tier | Subnets | What runs here | Internet route |
|---|---|---|---|
| Public | 10.0.0.0/24 (AZ-a), 10.0.1.0/24 (AZ-b) | Application Load Balancer, NAT gateways | Internet gateway |
| Private – app | 10.0.10.0/24, 10.0.11.0/24 | ECS Fargate tasks running the statement-service container, VPC endpoints | Outbound only through NAT (or none, using endpoints) |
| Private – data | 10.0.20.0/24, 10.0.21.0/24 | RDS for MySQL 8.4 LTS (Multi-AZ) | **None** |

## Controlled access – security-group chain
| Security group | Inbound rule |
|---|---|
| `sg-alb` | 443 from the internet (WAF in front) |
| `sg-app` | 8080 **only from `sg-alb`** |
| `sg-db`  | 3306 **only from `sg-app`** |
| `sg-endpoints` | 443 from `sg-app` |

Nothing in the app or data tier has a public IP. The database is created with *Publicly accessible = No*.

## How each bank requirement is met
| Requirement | Design decision |
|---|---|
| **Private networking** | App and DB in private subnets; DB subnets have no internet route; S3, ECR, Secrets Manager, KMS and CloudWatch reached through VPC endpoints (PrivateLink), so traffic never crosses the public internet. |
| **Encrypted storage** | RDS storage, automated backups and snapshots encrypted with a customer-managed KMS key; S3 statement bucket uses SSE-KMS, Block Public Access, versioning and Object Lock; EBS/ephemeral Fargate storage is encrypted by default. |
| **Encryption in transit** | HTTPS only on the ALB (ACM certificate, TLS 1.2+); JDBC to RDS over TLS (`sslMode=VERIFY_IDENTITY`, `require_secure_transport=ON`). |
| **Controlled access** | Least-privilege IAM task role (read one secret, read/write one S3 prefix); MFA for humans; no long-lived access keys; no SSH – Fargate has no hosts to log in to. |
| **High availability** | ALB across 2 AZs, ≥ 2 tasks, RDS Multi-AZ with automatic failover. |
| **Audit & monitoring** | CloudTrail, VPC Flow Logs, CloudWatch logs/alarms, GuardDuty, AWS Config rules. |
| **Threat protection** | AWS WAF (managed rule groups + rate limiting) on the ALB; ECR image scanning. |

## Azure equivalent (same design)
| AWS | Azure |
|---|---|
| VPC, public/private subnets | Virtual Network, subnets, NSGs |
| ALB + WAF | Application Gateway v2 with WAF (or Front Door + WAF) |
| ECS Fargate / ECR | Azure Container Apps (or AKS) / Azure Container Registry |
| RDS for MySQL | Azure Database for MySQL – Flexible Server (private access or Private Link) |
| S3 + KMS | Blob Storage + customer-managed key in Key Vault |
| Secrets Manager | Key Vault (secrets via managed identity) |
| CloudWatch / CloudTrail / GuardDuty | Azure Monitor / Activity Log / Defender for Cloud |
