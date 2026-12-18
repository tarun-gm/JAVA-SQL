# Task 2 – Managed MySQL 8.4 LTS: Amazon RDS vs Azure Database for MySQL Flexible Server

Stack: Java 21 service, JDBC, MySQL 8.4 LTS, private networking, encryption at rest, HA across zones.

| Aspect | Amazon RDS for MySQL | Azure Database for MySQL – Flexible Server |
|---|---|---|
| MySQL 8.4 LTS | GA since Nov 2024 | GA since Sep 2025 (preview from Nov 2024) |
| High availability | Multi-AZ (synchronous standby, automatic failover); Multi-AZ DB cluster option | Zone-redundant HA (hot standby in another zone, 99.99 % SLA) or same-zone HA |
| Private networking | DB subnet group in private subnets, security groups | VNet integration (private access, delegated subnet) or Private Link |
| Encryption at rest | KMS (AWS-managed or customer-managed key) | Service-managed or customer-managed key (Key Vault / Managed HSM) |
| Authentication | Native MySQL users, IAM database authentication, Secrets Manager rotation | Native MySQL users, Microsoft Entra ID authentication |
| Backups | Automated backups + point-in-time restore, snapshots | Automated backups + point-in-time restore, zone-redundant backup option |

## Amazon RDS for MySQL
**Advantages**
1. **Earlier and longer production history for 8.4** – available in all commercial regions since Nov 2024, integrated with the FIPS-validated AWS-LC crypto module, and upgradable from 8.0 with managed Blue/Green deployments (low-risk, low-downtime upgrades).
2. **Tight security integration** – KMS-encrypted storage/backups, IAM database authentication and Secrets Manager (including managed master-password rotation) keep credentials and keys under one access-control system.

**Limitations**
1. **No OS or SUPER-level access** – privileges are restricted and some plugins/settings cannot be changed; anything needing host access is impossible.
2. **Encryption must be chosen at creation** – an existing unencrypted instance cannot be encrypted in place (snapshot → encrypted copy → restore); and in the classic Multi-AZ instance setup the standby cannot serve reads, so you pay for capacity that sits idle.

## Azure Database for MySQL – Flexible Server
**Advantages**
1. **Zone-redundant HA with a 99.99 % uptime SLA** and zone-redundant backups, plus a dedicated load-balancer path that avoids DNS changes during failover (for servers using public access/Private Link).
2. **Strong private-network and key options** – VNet-integrated private access or Private Link, customer-managed keys in Key Vault including Managed HSM, and Entra ID authentication.

**Limitations**
1. **HA mode is fixed at server creation** (same-zone vs zone-redundant cannot be changed later), and VNet-integrated servers need a dedicated delegated subnet; the dedicated-SLB failover optimisation is not available for VNet-integrated servers.
2. **Newer 8.4 support** – GA only since Sep 2025, so there is less production history than on RDS, and some features are still in preview (check the service's "what's new" page before relying on them).

## Recommendation for this bank
Either service meets the requirements. If the bank is already on AWS, choose **RDS for MySQL 8.4, Multi-AZ, KMS CMK, private subnets** (the design drawn in `architecture.svg`). Choose Azure when the rest of the bank's estate and identity (Entra ID) is on Azure.

*Sources checked 18 Dec 2026: AWS "RDS for MySQL now supports MySQL 8.4 LTS" (21 Nov 2024) and AWS Database Blog on 8.4 GA; Microsoft Learn "What's new – Azure Database for MySQL" and the Azure MySQL 8.4 GA announcement (Sep 2025). Re-check before a real purchase decision; features change.*
