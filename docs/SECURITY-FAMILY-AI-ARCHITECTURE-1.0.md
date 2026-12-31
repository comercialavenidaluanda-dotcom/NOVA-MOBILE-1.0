# NOVA MOBILE — Security, Family and AI Architecture 1.0

Status: approved architecture baseline; feature rollout staged.
Scope: NOVA SHIELD, NOVA FAMILY, NOVA AI, NOVA SOS, NOVA WELLNESS, NOVA HOME and NOVA CARE.

## 1. Product modules

### NOVA SHIELD
Device security posture, suspicious app/permission guidance, phishing and unsafe-link warnings, privacy controls, account/session protection, lost-device workflow and security incident history. Android capabilities must respect platform permissions and OEM support.

### NOVA FAMILY
Guardian-managed family groups, child/teen profiles, invitations and acceptance, age-appropriate app approval, screen-time schedules, per-app limits where supported, content safety guidance, trusted contacts, family check-ins and optional location sharing. Each family member must receive clear notice appropriate to age and capability. Location sharing is off by default and revocable.

### NOVA AI
A controlled AI gateway with model/provider adapters, prompt and output safety checks, privacy redaction, rate limits, usage metering and user feedback. Local inference is preferred when capable and practical. Cloud inference requires clear notice and appropriate consent. Do not train on private family, health or location data by default.

### NOVA SOS
User-triggered emergency flow, trusted contacts, optional location sharing, explicit confirmation, send/failure/retry states and native emergency-call fallback. Never report successful delivery without provider acknowledgement. Emergency numbers and dispatch integrations must be verified per country.

### NOVA WELLNESS
Optional digital wellbeing, user-entered check-ins, reminders and authorised wearable/Health Connect summaries. Not a diagnostic or medical emergency service.

### NOVA HOME
Consent-based integrations with compatible cameras, alarms, smoke/gas sensors and home automation providers. Camera/microphone access must be visible, authorised and logged. No covert surveillance.

### NOVA CARE
Accessible safety assistance for older adults and people needing support, based on user-selected trusted contacts, reminders and SOS. Avoid medical claims.

## 2. Family trust and parental controls

Family roles: family_owner/guardian, co_guardian, child_profile, teen_profile and invited_member. A family group is separate from a business tenant.

Controls include:
- guardian invitation and acceptance lifecycle;
- age band and applicable country policy;
- app installation/approval settings where Android supports them;
- schedules and daily limits;
- web/content safety settings where supported;
- trusted contacts and emergency profile;
- optional check-in and location-sharing policy;
- guardian activity log and child-visible explanations;
- pause, revoke, export and deletion workflows.

Do not promise full device blocking or silent monitoring on ordinary Android installations. Stronger controls may require Android Enterprise/device-owner provisioning, OEM support or a managed profile. A parent cannot secretly enable a child's microphone/camera or read private messages.

## 3. Consent and privacy records

Persist versioned consent records with subject, guardian where applicable, purpose, scope, notice version, timestamp, method, expiry/revocation and evidence reference. Keep separate consent for:
- family membership;
- location sharing;
- health/wearable data;
- camera/home integrations;
- cloud AI processing;
- marketing and analytics.

Consent revocation must stop future processing where applicable and trigger deletion/retention workflows. Legal basis for child processing and guardian authority must be checked for each country.

## 4. AI safety and data minimisation

AI may classify suspicious signals and recommend next steps, but must not autonomously:
- contact emergency services;
- disclose a person's location;
- activate camera or microphone;
- punish or lock a child account;
- make medical diagnoses;
- execute high-impact device-management commands.

High-impact actions require human confirmation and server-side authorisation. AI outputs are advisory and must identify uncertainty. Store minimal interaction metadata; avoid retaining raw prompts containing personal data unless the user opts in and retention is disclosed.

## 5. Security event lifecycle

observed -> triaged -> user_notified -> action_recommended -> user_or_admin_approved -> action_completed / dismissed -> closed.

Every event includes event_id, actor, subject, tenant/family scope, severity, category, timestamp, source, policy version, correlation_id and outcome. Security audit is append-only. Location and child data must not be copied into broad analytics logs.

## 6. Suggested service data model

- family_groups, family_memberships, guardian_relationships
- child_profiles, parental_policies, app_approval_requests
- screen_time_rules, family_checkins, trusted_contacts
- consent_records, location_share_sessions, location_share_recipients
- security_events, security_incidents, device_posture
- sos_events, sos_delivery_attempts, emergency_profiles
- wellbeing_checkins, wellbeing_reminders, wearable_links
- home_devices, home_integrations, home_access_grants
- ai_preferences, ai_request_metadata, ai_safety_events
- privacy_requests, data_retention_jobs, audit_events

Sensitive rows are encrypted and scoped. Child, location, health and home-security records use stricter policies than ordinary account metadata.

## 7. API boundaries

- All shared family and security operations go through authenticated APIs.
- Family membership and guardian authority are verified server-side.
- Device tokens are not accepted as proof of guardian authority.
- Location sharing uses short-lived grants with recipient, purpose and expiry.
- Emergency delivery adapters return explicit accepted/delivered/failed/unknown states.
- AI gateway strips unnecessary identifiers and enforces per-user/tenant budgets.
- Audit events are written by trusted server transactions, never by arbitrary client input.

## 8. Android implementation boundary

The existing NOVA FAMILY screen stores trusted contacts locally in SharedPreferences. It is not yet a cloud family service and does not provide remote parental controls or GPS sharing. Preserve the local feature while migrating behind repository interfaces after backend authentication is available.

Android 1.0 can provide local settings, permission education, trusted-contact management, user-triggered SOS preparation and device-security guidance. Cloud invitations, cross-device family sync, guardian policies and regional administration require the backend stages described in CLOUD-PLATFORM-ARCHITECTURE-1.0.md.

## 9. Release acceptance criteria

- [ ] Family invitations and guardian authority verified server-side.
- [ ] Tenant and family isolation tests pass.
- [ ] Consent is versioned, visible, revocable and auditable.
- [ ] Location sharing is off by default and time-limited.
- [ ] Child-facing explanations and age-appropriate defaults reviewed.
- [ ] AI privacy redaction and safety tests pass.
- [ ] No covert camera/microphone/location behaviour.
- [ ] SOS reports delivery state accurately and preserves native emergency access.
- [ ] Sensitive data is excluded from routine analytics/logs.
- [ ] Data retention, export and deletion flows tested.
- [ ] Country-specific legal/privacy review completed before production.

## 10. Non-goals

This module does not replace emergency services, certified medical devices, Android Enterprise/MDM, a home alarm monitoring centre or a guardian's legal responsibilities. Platform and provider limitations must be communicated clearly.
