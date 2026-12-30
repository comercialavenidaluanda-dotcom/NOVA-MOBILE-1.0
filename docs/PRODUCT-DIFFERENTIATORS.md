# NOVA MOBILE — Differentiating Product Capabilities

## Product direction

NOVA should compete through a coherent, useful and privacy-respecting mobile experience rather than by copying isolated features from other launchers. Features below are planned capabilities; they must only be marked complete after implementation and tests.

## Differentiators

### 1. NOVA Smart Spaces
- Create separate Work, Personal, Study and Travel spaces.
- Each space has its own favourite apps, shortcuts and visual identity.
- Switch spaces without duplicating installed applications.
- Keep all space configuration local by default.

### 2. NOVA Adaptive Home
- Responsive layouts for compact phones, large phones, tablets and foldables.
- Adjustable icon size, grid density, labels and accent colours.
- Wallpaper selection using Android's supported wallpaper picker.
- Optional high-contrast and large-text modes.

### 3. NOVA Quick Panel
- User-configurable shortcuts to Android Wi-Fi, Bluetooth, display, sound and battery settings panels where supported.
- Quick access to NOVA search, spaces and privacy centre.
- Never attempt to bypass Android permissions or silently change restricted system settings.

### 4. NOVA Smart Search
- Search installed applications and NOVA-created shortcuts.
- Offline-first local search.
- Optional future integrations for calendar and weather, each with explicit permissions and clear data handling.

### 5. NOVA Privacy Centre
- Explain which permissions NOVA uses and why.
- Provide shortcuts to Android app-permission settings.
- Local controls for stored preferences and diagnostics.
- No hidden collection, SIM interception or covert location tracking.

### 6. NOVA Accessibility
- TalkBack-friendly names and state descriptions.
- Large text, strong contrast and touch targets.
- Reduced motion and simpler layouts.
- Respect Android system font and display scaling.

### 7. NOVA Multilingual
- Portuguese (Portugal), English and French.
- Use Android string resources, not hard-coded UI text.
- Respect the device language by default, with an in-app override planned.

### 8. NOVA SYSTEM UPDATE
- Scheduled manifest checks with user-visible status.
- Validate signed metadata, channel, version, minimum SDK and download integrity.
- Stable by default; Beta requires explicit opt-in.
- Use Google Play or Android's user-approved package installer; no silent install claims.

## Delivery order

**Before first Debug APK**
1. Security hardening and code review.
2. Refactor critical responsibilities out of MainActivity.
3. Add tests and make CI build, test and lint.
4. Improve responsive launcher and accessibility baseline.
5. Validate update-manifest parsing and error handling.

**After the first validated Debug APK**
1. Smart Spaces and adaptive home personalisation.
2. Quick Panel and Privacy Centre.
3. Multilingual resources.
4. Smart Search extensions.
5. Signed update distribution and staged rollout.

## Non-goals for a normal launcher

NOVA must not claim to replace Android firmware, silently install applications, bypass carrier locks, or obtain privileged device-control powers without the relevant OEM, Android Enterprise/MDM or platform-authorised deployment.
