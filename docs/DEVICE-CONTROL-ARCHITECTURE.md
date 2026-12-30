# NOVA DEVICE CONTROL — Architecture 1.0

## Purpose
A consent-based device-financing and lifecycle-management platform for retailers and creditors. It links a financed handset to a customer, a signed instalment contract, a store and a device record. It is not a carrier SIM-lock system and does not replace Android, iOS, a mobile operator or a regulator.

## Product principles
- Explicit customer disclosure and consent before enrolment and device management.
- Device identifiers are used for inventory matching and fraud prevention, not as a secret tracking mechanism.
- No covert monitoring, SIM interception, location tracking by default, or remote wipe for debt collection.
- No automatic lock solely because a payment webhook is late. Apply a documented grace period, notice, human review and a recorded manager approval.
- A restriction must show the creditor's identity, reason, balance/contact channel and a route to dispute or regularise.
- Preserve emergency calling and access to payment/support information wherever the platform permits. Prefer a limited financed-device mode over a destructive or permanent lock.
- Every command is authenticated, role-authorised, time-stamped, reason-coded and auditable. Dual approval can be required for high-impact actions.
- Unlock promptly after confirmed settlement, correction, dispute resolution or creditor cancellation.
- Never block a SIM or blacklist an IMEI through an operator unless the creditor has a separate lawful operator/regulatory process.

## Core modules
1. Retailer and store management: companies, branches, store managers, sales agents and permissions.
2. Device registry: brand, model, serial, IMEI/IMEI2 where lawfully available, eSIM capability, purchase source, ownership status and enrolment state. Encrypt identifiers at rest and mask them in routine views.
3. Customer and consent: identity verification, contact details, contract version, consent timestamp, device-management disclosure and copy of signed documents.
4. Financing: cash price, down payment, financed principal, fees, interest where lawful, instalment plan, due dates, payments, receipts, arrears, grace period and settlement.
5. Device enrolment: Android Enterprise fully managed / device-owner provisioning for eligible devices; Apple Business / MDM supervised enrolment for eligible Apple devices. Record the actual management capability per device.
6. Command centre: request restriction, approve, execute through the platform-specific management provider, verify acknowledgement, revoke/unlock, and audit all state transitions.
7. SIM compatibility: record customer-reported carrier/country and device SIM/eSIM capabilities. SIM acceptance is determined by handset hardware, carrier bands, carrier locks and local regulations, not by NOVA.
8. Customer portal: contract, instalments, receipts, due dates, notices, support and dispute process.
9. Reporting: portfolio, outstanding balance, arrears ageing, recoveries, devices by status, store performance and complete audit history.

## Platform capability boundaries
### Android
- Standard consumer apps cannot freely read IMEI on modern Android versions. Collect it through authorised retail/OEM/enterprise provisioning processes or verified inventory input; do not promise that the installed app can always read it.
- Strong device-level management requires Android Enterprise fully managed/device-owner provisioning, normally during initial setup or after factory reset, and only for appropriately owned/consented devices.
- Implement a DPC/EMM integration only after selecting and validating an Android Enterprise management provider. A normal launcher APK is not a device-owner agent.
- Test every supported OEM/model and Android release. Do not use Accessibility abuse, hidden APIs or root exploits.

### iOS
- An ordinary App Store app cannot silently become a device administrator or impose a creditor-controlled full-device lock.
- Device management requires Apple Business/MDM enrolment and eligible supervision. Managed Lost Mode is intended for lost/stolen supervised devices, not as a debt-collection shortcut.
- For financed iPhones, use contract/customer portal, payment reminders and management actions actually supported by the chosen Apple MDM programme. Do not promise Android-equivalent enforcement.

### SIM and IMEI
- NOVA does not unlock carrier-locked phones, change radio bands, activate eSIM profiles, or guarantee service on every international network.
- IMEI blacklisting/network barring is an operator/regulatory process and is outside the authority of a retail app.
- Never disable emergency calling or alter SIM/network settings to pressure payment.

## Roles and authorisation
- Platform Owner: configures creditor organisations and policy.
- Creditor Administrator: manages contracts, portfolio and store permissions.
- Store Manager: registers sales, reviews arrears and submits restriction requests for their own store.
- Finance Officer: reconciles payments and confirms settlement.
- Compliance/Auditor: read-only access to contracts, consents, commands and audit logs.
- Customer: sees their own contract, notices, receipts and dispute/support options.

A store manager cannot change a contract, erase a device, or execute an unapproved high-impact command. Restriction requests must reference a contract, an overdue state, delivered notice and a reason. The server must re-check current balance and approval immediately before execution.

## Device status lifecycle
draft -> sold -> contract_signed -> enrolment_pending -> enrolled -> active
Possible controlled states: payment_due, grace_period, restriction_requested, restriction_approved, restricted, disputed, settled, released, lost_or_stolen.
Every transition records actor, timestamp, reason, source event and provider response. A disputed or paid contract suspends collection-related restriction actions until reviewed.

## Security and privacy
- Tenant isolation by creditor and store; least-privilege role-based access.
- Encrypt IMEI, serial and customer identity data; display masked identifiers by default.
- Never store payment-card PINs, banking credentials or SIM authentication secrets.
- Signed, short-lived device commands; replay protection; idempotency keys; server-side authorisation.
- Immutable audit events for consent, payment, notice, approval, restriction and release.
- Data retention and deletion schedules, customer access/correction process, incident response and privacy impact assessment.
- Legal review required for Angola personal-data, consumer-credit, electronic-communications and contract requirements before live deployment. The Angolan personal-data framework includes specific provisions on credit/solvency data; obtain current legal advice and any required regulator authorisation before processing.

## Delivery plan
### Phase A — Creditor console and contract ledger
Build the data model, store roles, customer/device registry, instalment schedule, payment ledger, notice history, consent capture and immutable audit log. No remote restriction command is enabled.
### Phase B — Android pilot
Select a supported EMM/Android Enterprise provider, provision test devices as fully managed, verify restriction and release behaviour, preserve emergency/support paths, and complete security testing.
### Phase C — iPhone pilot
Select an Apple-compatible MDM provider and Apple Business enrolment path. Implement only supported management actions; provide contract/payment workflow where device restriction is unavailable.
### Phase D — Carrier and international compatibility
Create a maintained compatibility catalogue for supported models, bands, SIM/eSIM types and operator requirements. Any operator-side IMEI barring requires a separate authorised agreement and process.

## Acceptance criteria before any production restriction
- Signed contract and explicit device-management consent exist.
- Device ownership and enrolment mode are verified.
- Payment ledger confirms an overdue amount after grace period.
- Customer notice and dispute route are recorded.
- Human approval is recorded by an authorised role.
- Platform confirms it supports the exact requested action on that device.
- Emergency/support access and release procedure are tested.
- Independent security, privacy and legal reviews are complete.
