# NOVA DEVICE CONTROL — Multi-company Data Model 1.0

## 1. Tenancy model
The platform is multi-company (multi-tenant). Each creditor organisation is a tenant. A tenant may own multiple stores/branches. Customers, devices, contracts, instalments, payments, notices and management requests are scoped to exactly one tenant. A device can have only one active financing contract at a time.

Required scope columns:
- creditor_id: tenant identifier on all tenant-owned records.
- store_id: branch identifier where the record was created or is managed, where applicable.
- created_by / updated_by: authenticated actor identifiers.
- created_at / updated_at: UTC timestamps.

Never trust creditor_id or store_id supplied by a client. Derive tenant membership and allowed store scope from the authenticated server-side identity. Reject cross-tenant references even when a caller knows another record UUID.

## 2. Logical entities

### creditor_organisations
- id (UUID primary key)
- legal_name, trading_name, registration_number, tax_number
- status (pending, active, suspended, closed)
- country_code, default_currency (AOA)
- created_at, updated_at

### stores
- id (UUID primary key), creditor_id (foreign key)
- name, code, address, municipality, province
- status (active, suspended, closed)
- created_at, updated_at
- Unique (creditor_id, code)

### memberships
- id, creditor_id, user_id, store_id nullable
- role (platform_owner, creditor_admin, store_manager, sales_agent, finance_officer, auditor)
- status (invited, active, suspended, revoked)
- created_at, updated_at
- Store-scoped roles must have an allowed store_id. Creditor-wide roles may have null store_id.

### customers
- id, creditor_id, primary_store_id
- legal_name, phone, email, identity_type, identity_reference_encrypted
- identity_reference_masked, status
- created_at, updated_at
- Minimise identity data; do not store more than the contract and applicable law require.

### devices
- id, creditor_id, store_id
- manufacturer, model, model_code, serial_encrypted, serial_masked
- imei1_encrypted, imei1_masked, imei2_encrypted, imei2_masked
- sim_form_factor, esim_supported, carrier_lock_status, device_platform
- ownership_status, enrolment_provider, enrolment_state, capability_profile
- lifecycle_status, created_at, updated_at
- Encrypted identifiers must never be exposed in normal list APIs. Use a keyed HMAC fingerprint for duplicate detection; do not use an unsalted hash of an IMEI.

### finance_contracts
- id, creditor_id, store_id, customer_id, device_id
- contract_number, currency (AOA), cash_price, down_payment, financed_principal
- fees, interest_terms, total_payable, instalment_count, frequency
- signed_document_reference, contract_version, signed_at, management_consent_at
- status (draft, offered, signed, active, overdue, disputed, settled, cancelled, default_review)
- grace_period_days, next_due_date, created_by, created_at, updated_at
- Unique (creditor_id, contract_number)
- Prevent more than one active financing contract for a device.

### instalments
- id, creditor_id, contract_id, sequence_number
- due_date, amount_due, amount_paid, status (scheduled, due, partial, paid, overdue, waived)
- created_at, updated_at
- Unique (contract_id, sequence_number)

### payments
- id, creditor_id, contract_id, instalment_id nullable
- amount, currency, method (cash, bank_transfer, card, mobile_money, other)
- external_reference, received_at, reconciled_at, reconciled_by
- status (pending, confirmed, reversed, rejected)
- Never store card PIN, CVV, online banking credentials or SIM authentication secrets.

### customer_consents
- id, creditor_id, customer_id, device_id, contract_id
- consent_type (financing_terms, device_management, privacy_notice, communications)
- document_version, consent_status, captured_at, capture_method, evidence_reference
- Consent must be explicit, informed, separately recorded and revocable where applicable.

### notices
- id, creditor_id, contract_id, customer_id
- notice_type (payment_reminder, overdue_notice, restriction_warning, release_confirmation)
- channel, content_template_version, sent_at, delivery_status, delivery_reference

### restriction_requests
- id, creditor_id, store_id, contract_id, device_id, requested_by
- reason_code, evidence_reference, requested_at
- approval_status (pending, approved, rejected, cancelled)
- approved_by, approved_at, rejection_reason
- provider_action, provider_reference, execution_status, executed_at, released_at
- No direct device action is available in Phase A. Phase B/C must execute only through a verified supported EMM/MDM provider.

### audit_events
- id, creditor_id, store_id nullable, actor_user_id
- entity_type, entity_id, action, reason_code
- before_state, after_state, request_id, correlation_id
- created_at, source_ip_hash, user_agent_summary
- Append-only. Application roles cannot update or delete audit events.

## 3. Access-control matrix

| Role | Tenant-wide | Store-scoped | Key permissions |
|---|---|---|---|
| Platform Owner | Platform scope | All stores by policy | Configure tenants; audited support access |
| Creditor Admin | Own creditor | All own stores | Manage staff, contracts, policy and reports |
| Store Manager | No | Assigned stores | Register sales, review local contracts, request restriction |
| Sales Agent | No | Assigned store | Register customers, devices and draft sales |
| Finance Officer | Own creditor | Assigned scope | Reconcile payments, settle contracts |
| Auditor | Read-only own creditor | Assigned scope | Inspect records and audit history |
| Customer | Own customer records only | None | View own contract, payment, notice and dispute |

High-impact commands require server-side authorisation, a current overdue ledger, completed notice/grace period, human approval and a supported device-management provider. Store managers request; they do not bypass approval.

## 4. Row-level security and API rules
- Enable row-level security on every tenant table.
- Derive tenant scope from verified membership claims or a trusted server-side membership lookup.
- Every foreign-key relationship must validate that referenced rows share the same creditor_id.
- Store-scoped users may access only records whose store_id is in their active membership scope, subject to explicit finance/audit policy.
- Do not expose service-role credentials in Android/iOS applications.
- Mutations must use authenticated APIs or tightly scoped database functions; validate role and tenant again server-side.
- Use composite unique constraints and indexes beginning with creditor_id for tenant-scoped queries.
- Keep audit_events append-only and deny client direct writes; write audit records in trusted server-side transactions.
- Rate-limit authentication, IMEI lookup and management-command endpoints. Use idempotency keys for payment and command callbacks.
- Do not allow tenant admins to query, enumerate or infer other tenants' identifiers.

## 5. State and transaction invariants
1. Contract, customer and device must belong to the same creditor.
2. A device cannot have two active finance contracts.
3. Payment confirmation and instalment balance update must be atomic and idempotent.
4. A contract becomes settled only when reconciled confirmed payments cover the amount due under its terms.
5. A dispute or settlement blocks new collection restriction approvals until resolved.
6. A restriction request is not an executed restriction; provider acknowledgement is required before status becomes restricted.
7. Release is tracked until provider acknowledgement; no UI may claim the device is unlocked before confirmation.
8. Every privileged action creates an immutable audit event.

## 6. Deployment sequence
- Phase A1: implement tenant schema and RLS in a dedicated NOVA DEVICE CONTROL backend project.
- Phase A2: build creditor onboarding, stores, staff memberships and role administration.
- Phase A3: add customer/device registry, contracts, instalments and payment reconciliation.
- Phase A4: add consent, notice, dispute and audit flows.
- Phase B: select and integrate Android Enterprise EMM provider for a small test fleet.
- Phase C: assess Apple Business/MDM provider capabilities and supported enrolment routes.
- Phase D: production security, privacy, consumer-credit and legal review.

Do not connect this data model to a production database until the backend project, owner, environment, backup and migration process are explicitly confirmed.
