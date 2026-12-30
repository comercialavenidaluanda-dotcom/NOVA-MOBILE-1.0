# NOVA SYSTEM UPDATE — Architecture 1.0

## Objective
Provide a permanent System Update page in NOVA Settings. Users can choose update preferences, see the installed version, check for a release, read release notes, and install updates through the official platform channel.

## Settings screen
Path: Settings > System > System update

Display:
- Product name and installed versionName / versionCode.
- Current release channel: Stable, Beta or Developer (only channels enabled for that installation).
- Last successful check and next scheduled check.
- Update status: Up to date, Update available, Downloading, Ready to install, Restart required, Paused, Failed.
- Release version, publication date, file size, minimum supported OS and release notes.
- Check now action.

User preferences:
- Automatic update checks: On / Off (default On).
- Download policy: Wi-Fi only (default) / Wi-Fi and mobile data.
- Installation policy: Notify and ask (default); automatic installation only where the official store / managed-device policy supports it.
- Release channel: Stable by default. Beta requires explicit opt-in and a warning.
- Optional quiet hours for notifications.
- Metered-network and low-battery safeguards.

## Release and delivery architecture
1. CI builds and tests a release from a protected, reviewed source revision.
2. Release pipeline signs Android application packages with a protected production signing key. Signing secrets must never be committed to Git.
3. Publish Android releases to Google Play (recommended) or a controlled enterprise distribution channel. GitHub Actions artifacts are for CI/testing and are not a production update channel.
4. Publish iOS releases through App Store Connect / Apple App Store or an eligible Apple business distribution channel. iOS apps cannot silently replace or self-install their own binary.
5. Maintain a release manifest/API containing version, build number, platform, channel, minimum supported OS, mandatory/optional flag, release notes, package/store URL, checksum and publication timestamp.
6. The client periodically checks the manifest over HTTPS with cache control and exponential backoff. The service must not expose private signing keys.
7. Validate platform, version monotonicity, channel, minimum OS, package hash and trusted store/signature before showing an update.
8. Deliver the update using the platform's supported installer/store mechanism. Never bypass user consent, OS security prompts or store review.
9. Record anonymous operational telemetry only where disclosed and consented; do not collect IMEI or location for update checking.

## Platform behaviour
### Android
- Prefer Google Play in-app updates (flexible or immediate) when installed from Google Play and supported by the current Play Core API.
- For managed corporate devices, use the organisation's approved EMM/managed Google Play policy.
- If distributed outside Play, use a signed APK and Android's normal package installer with explicit user approval. Android may require the user to authorise that source. Do not silently install updates on ordinary consumer devices.
- The launcher app cannot update Android firmware, modem firmware or the whole operating system. Firmware OTA requires an OEM/platform-signed update system.

### iOS
- Use App Store Connect and the App Store update mechanism. The app may direct the user to its App Store product page and display release information.
- Automatic app updates are controlled by iOS/App Store settings and Apple distribution policies, not by a third-party app setting that silently installs an update.
- For supervised corporate devices, an Apple-compatible MDM may manage app deployment under Apple's supported rules. Do not promise arbitrary self-updating or creditor-controlled OS updates.

## Security, safety and reliability
- TLS/HTTPS only; signed releases; checksum validation; production signing key held in protected CI secrets or a managed signing service.
- Protect release publication with branch protection, review, CI tests and least-privilege release permissions.
- Never accept downgrade or rollback packages unless explicitly approved and signed as a recovery release.
- Keep at least one known-good release and document rollback/recovery procedures.
- Stage rollout (internal, pilot, percentage rollout, general availability); stop rollout automatically on crash/error thresholds where telemetry is lawfully available.
- Separate mandatory security notices from optional feature releases. A mandatory notice must not imply that the app can override platform installation rules.
- Provide accessible release notes, support link, retry option and a clear failure message.
- Update checks must not block emergency calling, device functions or the user's ability to access settings.

## Versioning policy
- Semantic version: MAJOR.MINOR.PATCH (for example 1.2.0).
- Android versionCode is an integer that increases for every published build; versionName is the human-readable semantic version.
- iOS CFBundleShortVersionString and CFBundleVersion must increase according to Apple's requirements.
- Stable is the default channel. Beta and Developer are opt-in and must be clearly identified.
- Security fixes may be released outside the normal feature cadence after review and testing.

## Initial delivery milestones
### Update foundation
- Add System Update entry in Settings.
- Show installed version and build number.
- Store update preferences locally.
- Add a secure update-manifest client and manual check.
- Add release notes and status/error states.
### Android store integration
- Configure Play Console / application signing and Play in-app update flow.
- Add managed Play support for eligible enterprise devices.
- Validate staged rollout and recovery.
### iOS distribution
- Configure App Store Connect metadata and release workflow.
- Add App Store version lookup / open product page.
- Document Apple MDM deployment path for managed fleets.

## Acceptance criteria
- User can inspect installed version and update preferences.
- User can manually check and receive an accurate status.
- Automatic checks respect saved preferences and network policy.
- A release is only offered to a compatible platform/channel.
- Install uses the official platform mechanism and explicit platform permissions.
- Invalid signatures, checksums, unsupported builds and downgrades are rejected.
- Release notes, retry, error and recovery paths are tested.
