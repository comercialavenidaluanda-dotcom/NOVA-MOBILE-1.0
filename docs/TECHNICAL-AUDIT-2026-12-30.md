# NOVA MOBILE OS 1.0 — Technical and Product Audit

Audit date: 2026-12-30  
Repository: `comercialavenidaluanda-dotcom/NOVA-MOBILE-1.0`  
Scope: source tree, Android manifest, Gradle configuration, launcher UI, update flow and CI workflow.

## Executive result

The current deliverable is an Android launcher application, not a replacement Android operating system or firmware. The repository contains a Kotlin/Jetpack Compose application with app discovery, search, favourites, persistent preferences and a manual HTTPS update-manifest check.

**APK release gate: NOT APPROVED YET.** The latest GitHub Actions run was queued at the time of this audit. No successful build or installable artifact has been verified.

## Verified strengths

- Kotlin and Jetpack Compose foundation with Android 10+ minimum SDK.
- Launcher intent filters are present.
- App discovery uses Android launcher intents and package visibility query declaration.
- Search and app launching are implemented.
- Favourite apps persist through Preferences DataStore.
- Stable/Beta update manifest is hosted in the repository and fetched over HTTPS.
- GitHub Actions workflow exists and uploads a debug APK when the build succeeds.
- Repository has architecture documentation for device control, multi-tenant data and system updates.

## Findings and remediation

| Area | Finding | Priority | Required action |
|---|---|---:|---|
| Architecture | MainActivity.kt contains activity, state, UI, app discovery and update client in one large file | High | Split into data, domain, launcher, settings and update packages |
| State and lifecycle | DataStore writes create unmanaged IO coroutine scopes | High | Use lifecycle-aware or application-scoped repository operations |
| App discovery | App list is loaded once when the activity is created | Medium | Add refresh on resume and robust empty/error states |
| UI | Main screen has fixed four-column grid and limited adaptive layout; initial NOVA Quick Panel shortcuts now open Android Wi-Fi, Bluetooth and Internet settings panels with fallback intents | Medium | Add responsive grid, tablet/foldable support and display scaling |
| Accessibility | Accessibility labels and touch-target coverage are incomplete | High | Audit TalkBack, contrast, font scaling and minimum touch targets |
| Localisation | UI strings are hard-coded in Portuguese | Medium | Add resource-based PT-PT, EN and FR localisation |
| Personalisation | No wallpaper, icon-size or accent-colour controls | Medium | Add safe local personalisation settings |
| Updates | Manual manifest check only; automatic checks and package installation are not implemented | High | Implement scheduled checks, signed release metadata and platform-approved distribution |
| Update validation | Manifest response is parsed but has no schema/version/signature validation | High | Validate channel, versionCode, minimum SDK, HTTPS host and signed metadata |
| Security | Backup and cleartext transport defaults needed hardening | High | Disable app backup for sensitive preferences and disallow cleartext traffic |
| Testing | No unit/UI test suite was found in the inspected tree | High | Add parser, state, repository and Compose smoke tests |
| CI | Latest run remained queued; no green build was verified | High | Confirm runner execution, run tests and lint, then inspect artifact |
| Release | No production signing/release pipeline verified | High | Keep debug separate; protect signing credentials and verify release signatures |

## Functional change applied after initial inspection

- NOVA Quick Panel added to the launcher with Wi-Fi, Bluetooth and Internet settings shortcuts.
- Shortcuts use Android settings panels with fallback settings intents where supported.

## Security change applied

- Android application backup disabled.
- Cleartext HTTP traffic explicitly disabled.
- Application label changed to NOVA MOBILE.
- Existing launcher intents and Internet permission retained.

## Functional scope to add

1. NOVA Smart Spaces: user-defined Work, Personal, Study and Travel spaces with independent favourite app sets.
2. NOVA Adaptive Home: responsive icon grid, icon sizing, accent themes and wallpaper selection.
3. NOVA Quick Panel: configurable shortcuts to safe Android system panels and NOVA settings.
4. NOVA Privacy Centre: clear permission guidance, app privacy shortcuts and local data controls; no covert monitoring.
5. NOVA Smart Search: search installed apps, shortcuts and user-created spaces with offline-first behaviour.
6. NOVA Accessibility: large text, high contrast, TalkBack descriptions and reduced-motion options.
7. NOVA Multilingual: Portuguese (Portugal), English and French through Android resources.
8. NOVA SYSTEM UPDATE: real scheduled checks, signed metadata and user-confirmed installation through supported Android distribution mechanisms.

## Release acceptance gates

- [ ] Project builds successfully in GitHub Actions.
- [ ] Unit tests and Android lint pass.
- [ ] No unresolved critical or high-severity security findings.
- [ ] Launcher can be selected as Home and launch installed apps.
- [ ] Search, favourites and settings survive process restart.
- [ ] UI is usable at large font sizes and on narrow screens.
- [ ] Quick Panel shortcuts are tested on Android 10, 12, 14 and 15 devices/emulators.
- [ ] Update client handles offline, invalid JSON, unsupported SDK and invalid versions.
- [ ] Debug APK artifact is downloadable and installs on a physical Android 10+ device.
- [ ] Release signing and distribution are kept separate from Debug.

## Important platform boundary

NOVA MOBILE currently runs as an Android application. Full OS-level functions such as silent package installation, firmware updates, unrestricted device locking or privileged system control require OEM, Android Enterprise/MDM or platform-authorised capabilities. They must not be represented as available in a normal launcher.
