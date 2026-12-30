# NOVA MOBILE — Safety, Wellbeing, SOS, Climate and Smartwatch Integration

Date: 2026-12-30  
Status: Product architecture and implementation plan  
Target: NOVA MOBILE Android application, with future iOS companion and supported wearable integrations.

## 1. Product vision

NOVA MOBILE will provide a connected personal experience across phone and compatible smartwatch devices, organised around four pillars:

- NOVA Safety
- NOVA Wellbeing
- NOVA SOS
- NOVA Climate

The mobile app remains the primary control centre. A smartwatch can provide glanceable information, supported alerts and user-triggered actions where the watch platform and paired-device APIs allow them.

## 2. NOVA Safety

### Planned capabilities
- User-controlled safety profile with emergency contacts.
- Quick access to Android emergency and safety settings.
- Optional check-in timer: the user starts a timer and chooses trusted contacts to notify if they do not confirm they are safe.
- Optional location sharing during a user-triggered SOS or check-in escalation, with clear notice and explicit permission.
- Safety notifications for device battery, connectivity loss and wearable connection state, where available.
- Clear emergency information accessible from the lock-screen-compatible surfaces only where Android allows.

### Guardrails
- No covert location tracking, microphone/camera surveillance or SIM interception.
- Location sharing is off by default and must be explicitly enabled.
- The app must clearly identify who receives a notification and what information is shared.
- Do not claim to contact police, ambulance or fire services automatically unless a verified local emergency integration is actually available.
- Emergency calling must remain accessible through Android's native emergency interface.

## 3. NOVA Wellbeing

### Planned capabilities
- Daily wellbeing dashboard with user-entered mood, energy and rest check-ins.
- Hydration, movement and rest reminders configurable by the user.
- Optional activity, step, sleep and heart-rate summaries from compatible wearables and supported health platforms.
- Gentle goals and trends, not diagnoses.
- Notification controls, quiet hours and reduced-notification mode.

### Health data boundaries
- Health metrics are optional and require explicit permission/consent.
- Data should be minimised and stored locally by default.
- No medical diagnosis or emergency medical assessment.
- Heart rate, sleep and activity availability, accuracy and background access depend on the wearable, its vendor app, permissions and platform APIs.
- Any future cloud sync must be opt-in, encrypted and documented.

## 4. NOVA SOS

### Planned capabilities
- Prominent SOS action inside NOVA and optional smartwatch quick action where supported.
- Configurable emergency contacts and a pre-written emergency message.
- User confirmation or configurable press-and-hold protection to reduce accidental triggers.
- Share current location only after the user enables the feature and grants permission.
- Escalation status screen: preparing, sending, sent, failed, and retry.
- Offline fallback instructions: use the phone's native emergency call function; SMS delivery is not guaranteed without network coverage and a valid service.

### Safety and legal requirements
- Never simulate a successful dispatch if no supported service confirmed delivery.
- Do not make emergency service calls silently or automatically.
- Provide clear local emergency-number configuration and verify the numbers for each deployment country before release.
- Preserve access to native emergency calling even if NOVA is unavailable.

## 5. NOVA Climate

### Planned capabilities
- Current conditions, hourly forecast and multi-day forecast through a reputable weather provider.
- User-selected locations and optional current-location weather.
- Severe weather alerts where the provider and local coverage support them.
- Weather summaries on the home screen and compatible watch faces/tiles.
- Low-data mode, caching and clear last-updated timestamps.

### Data and privacy
- Location-based weather is optional.
- Manual city selection must be available without granting location permission.
- Show provider, update time and stale/offline state.
- Weather warnings must identify their source and geographic coverage. NOVA must not invent official warnings.

## 6. Smartwatch integration

### Android
- Start with Wear OS companion support and documented APIs.
- Explore Health Connect for user-authorised health data and supported data types.
- Use Wear OS Data Layer for paired-device communication where applicable.
- Use notifications, tiles and complications only through platform-supported watch APIs.
- Support a capability matrix by watch model, OS version and vendor.

### Other wearable ecosystems
- Evaluate Samsung Galaxy Watch, Google Pixel Watch and other Wear OS devices first.
- Apple Watch requires a separate iOS/watchOS companion application and Apple's approved frameworks; an Android app cannot directly control Apple Watch.
- Proprietary watches may require their official SDK or vendor app integration.
- Bluetooth pairing alone does not guarantee access to health sensors or emergency features.

### Initial watch features
1. Show time, date and weather summary.
2. Display NOVA notifications selected by the user.
3. Show phone/watch connection state.
4. Start a user-configured SOS flow where supported, with clear confirmation and delivery status.
5. Show wellbeing check-in reminders.
6. Show selected activity/health summaries only when authorised and supported.

## 7. Proposed architecture

- `safety/`: safety profile, trusted contacts, check-ins and notification policy.
- `sos/`: SOS state machine, confirmation, delivery adapters and audit events.
- `wellbeing/`: user check-ins, reminders and optional health-data adapters.
- `climate/`: weather provider interface, cache and forecast models.
- `wearable/`: capability discovery, paired-device status and platform adapters.
- `privacy/`: permissions, consent records, data export and deletion controls.

Use interfaces for weather and wearable providers so the app does not become locked to a single vendor. Keep sensitive data local by default. Require explicit user action before sending location or emergency messages.

## 8. Delivery stages

### Stage A — Android foundation
- Safety and wellbeing dashboard cards.
- Emergency contacts and local SOS preparation screen.
- Manual location/city selection for climate.
- Weather provider interface and cached forecast UI.
- Wearable compatibility and connection-status screen.
- Permission and privacy explanations.

### Stage B — Wear OS companion
- Companion app and paired-device communication.
- Weather tile/complication.
- Selected NOVA notifications and wellbeing reminders.
- User-triggered SOS entry point, subject to watch platform capabilities.

### Stage C — Health and safety integrations
- Health Connect adapter and supported wearable health summaries.
- Configurable check-in escalation.
- Verified weather alerts and additional provider coverage.
- Security, privacy, accessibility and battery tests.

### Stage D — iOS and other ecosystems
- Separate iOS companion app and Apple Watch integration.
- Vendor-specific SDK integrations where permitted.
- Compatibility certification and release matrix.

## 9. Release acceptance criteria

- [ ] Consent and permission flows reviewed.
- [ ] SOS states accurately report sent/failed; no false success.
- [ ] Native Android emergency access remains available.
- [ ] Location is never shared without user authorisation.
- [ ] Weather provider, timestamp and stale state are visible.
- [ ] Manual city selection works without location permission.
- [ ] Wearable capabilities are detected and described accurately.
- [ ] Health data is optional and user-authorised.
- [ ] Battery, offline and notification behaviour tested.
- [ ] Privacy, security and accessibility reviews passed.

## 10. Explicit non-goals

NOVA does not replace emergency services, a certified medical device, a dedicated satellite SOS device or a manufacturer's wearable health platform. Features vary by country, device, watch OS, connectivity and provider availability.
