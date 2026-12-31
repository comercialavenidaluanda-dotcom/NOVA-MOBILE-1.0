# NOVA MOBILE — Cloud Platform and Regional CEO Architecture 1.0

Status: approved architecture baseline; backend deployment pending.
Repository: NOVA-MOBILE-1.0
Decisions: cloud hosting; global customer access; regional CEO administration.

## 1. Architecture overview

NOVA MOBILE is a cloud-connected product with an Android client, a future iOS companion, Wear OS companion support, public API gateway, identity service, tenant-aware application services, relational database, object storage, event/notification service and observability.

The mobile application must remain useful offline for local device features. Cloud-dependent functions show explicit online, offline, pending-sync and failed states.

Logical flow:

Client apps -> TLS API gateway -> authentication and policy enforcement -> domain services -> PostgreSQL / object storage / event queue.
A separate regional CEO console uses the same APIs and policy engine; it must not query databases directly.

## 2. Cloud environments

- Separate development, staging and production environments.
- No production credentials, service-role keys or signing secrets in source code or mobile binaries.
- Secrets are stored in the hosting provider's secret manager.
- Infrastructure and database migrations are versioned and reviewed.
- Automated backups, point-in-time recovery where available, restore drills, health checks and incident alerts are release requirements.
- Provider-neutral service interfaces reduce lock-in. Select a concrete cloud/database vendor only after cost, data residency, legal and operational review.
- Start with a low-cost managed cloud footprint; scale services independently as usage grows.

## 3. Global access and tenant model

Global access means users may register and use the service from supported countries. It does not mean public access to private tenant data.

Core hierarchy:
- NOVA Platform
- Country / market
- Region / province / administrative area
- Organisation / company
- Branch / store
- User / device

Every tenant-owned record carries tenant_id and, where applicable, country_id, region_id and branch_id. Server-side identity determines scope; client-supplied tenant or region identifiers are never trusted.

Internationalisation:
- ISO country and region codes.
- Per-country language, timezone, currency, date and legal configuration.
- UTC timestamps in storage; local timezone in presentation.
- Region-specific data residency and retention policies can be enabled where legally required.

## 4. CEO regional governance

The CEO has a global executive overview and can drill down by country and region. Regional administrators see only their assigned country/region scope. Organisation administrators see only their own organisation.

Roles:
- platform_ceo: global aggregate visibility and explicitly authorised platform administration.
- platform_security_admin: security operations with audited, purpose-limited access.
- country_admin: assigned country scope.
- regional_admin: assigned region scope.
- organisation_admin: one organisation.
- branch_manager: assigned branches.
- end_user / family_manager / child_profile: personal and family scope.

The CEO dashboard must show aggregate business and operational indicators by default. Access to personal location, family records, camera feeds, health information or message content is not part of ordinary CEO visibility. Exceptional access requires a defined purpose, approval, time limit and immutable audit record.

## 5. Core cloud services

- Identity: account registration, verified email/phone, MFA, sessions, recovery and passkeys where supported.
- Organisation: countries, regions, tenants, branches and memberships.
- Device registry: device identity, app version, capabilities and enrolment state.
- Family: invitations, guardian relationships, age-appropriate profiles and consent.
- Security: risk events, device posture, incidents and response history.
- AI gateway: model routing, safety policy, consent, usage limits and redaction.
- Notification: push, email and SMS adapters with delivery state.
- Billing and subscriptions: plans, entitlements, invoices and provider-neutral payment adapters.
- Audit: append-only security and administrative events.
- Support: customer requests and controlled support access.

## 6. API and data rules

- Versioned REST/JSON API under /api/v1; publish OpenAPI contract before client integration.
- OAuth/OIDC-style short-lived access tokens and rotating refresh tokens.
- MFA for privileged accounts; step-up authentication for sensitive actions.
- Row-level security or equivalent server-enforced tenant and regional policies.
- Every endpoint validates role, tenant, country and region scope server-side.
- Idempotency keys for payments, notifications and device commands.
- Rate limits, abuse detection, request correlation IDs and structured audit logs.
- Encrypt traffic in transit and sensitive data at rest; field-level encryption for identity/device identifiers where appropriate.
- No secrets in APK, logs, crash reports or analytics events.

## 7. Data domains

identity, geography, organisations, memberships, devices, family, parental_controls, consents, security_events, sos_events, wellbeing, wearable_connections, ai_preferences, ai_interactions_metadata, notifications, subscriptions, billing, support_tickets and audit_events.

Sensitive payloads such as exact location, child data and health information are segregated, minimised, encrypted and subject to separate consent and retention rules.

## 8. Reliability and operations

- Multi-zone hosting where cost and provider allow.
- Health/readiness endpoints and service-level monitoring.
- Backup and tested restore procedures.
- Queue retries with dead-letter handling.
- Offline client queue with conflict-aware sync; server remains authoritative for shared records.
- Signed application/update metadata and staged rollout.
- Incident response, vulnerability disclosure and security patch process.
- Disaster recovery targets (RPO/RTO) must be agreed before production.

## 9. Implementation gates

A. Commit architecture and API contracts.
B. Select a dedicated NOVA MOBILE cloud project and confirm account owner, region, free-tier/cost limits and backup policy.
C. Deploy identity, tenant and geography foundation in staging.
D. Add security, family, consent and audit services.
E. Implement CEO regional API and web console.
F. Connect Android clients with safe feature flags.
G. Run isolation, access-control, privacy, load and recovery tests.
H. Production launch only after operational and legal sign-off.

Important: no live cloud project, database or paid resource is provisioned by this architecture commit. Production credentials and provider selection must not be guessed or borrowed from NOVA HOSPITAL ERP.
