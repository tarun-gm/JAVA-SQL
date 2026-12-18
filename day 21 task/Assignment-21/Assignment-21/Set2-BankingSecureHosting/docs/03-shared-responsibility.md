# Task 3 – Shared-responsibility model for this deployment

**Principle:** the cloud provider secures the cloud (the infrastructure and managed services); the bank secures what it puts *in* the cloud (its data, identities, configuration and code). The more managed the service, the more the provider handles – but the bank is **never** relieved of responsibility for its data.

| Layer | AWS | Bank |
|---|---|---|
| Physical data centres, hardware, power, network fabric | ✔ | |
| Hypervisor, Fargate host OS and patching | ✔ | |
| RDS engine host OS, minor-version patch *mechanism*, Multi-AZ failover machinery | ✔ | chooses maintenance window, approves major upgrades (8.0 → 8.4) |
| S3 / KMS / Secrets Manager service availability and durability | ✔ | |
| VPC design: subnets, route tables, security groups, NACLs, endpoints | provides the tools | ✔ configures and reviews them |
| IAM: users, roles, MFA, least privilege, access reviews | provides IAM | ✔ |
| Encryption: turning it on, key policies, key rotation, who can use the keys | provides KMS | ✔ |
| Data: classification, retention, deletion, customer privacy, backups' retention period | | ✔ |
| Database: schema, DB users and grants, password policy, query/SQL injection safety | | ✔ |
| **Container image: base-image choice, patching, vulnerabilities in the JRE and libraries** | | ✔ |
| **Application code: authentication, authorisation, input validation, secure coding** | | ✔ |
| Secrets handling: storage, rotation, never baking into images | provides Secrets Manager | ✔ |
| Logging & monitoring: enabling CloudTrail/Flow Logs, alarms, log retention, reviewing alerts | provides services | ✔ |
| Incident response and breach notification | assists | ✔ |
| Regulatory compliance (the bank's regulator, audits, data residency) | provides compliance reports/artifacts | ✔ accountable |
| Resilience testing: DR plan, restore drills, load testing | | ✔ |

## What the bank remains responsible for (summary)
1. All **data** and its classification, encryption configuration, retention and lawful use.
2. **Identity and access** – IAM roles, MFA, joiner/mover/leaver, DB accounts.
3. **Network configuration** – security groups, subnets, WAF rules, endpoint policies.
4. **The workload itself** – application code, container image and dependency patching, database schema and queries.
5. **Secrets and keys** – storage, rotation, access.
6. **Monitoring, alerting and incident response.**
7. **Compliance and audit** with the bank's regulator, and **backup/DR testing**.

Service-model note: RDS, S3, KMS and Secrets Manager are PaaS-style managed services (provider runs the platform); Fargate removes server management but the bank still owns the container; the application and data are the bank's in every case.
