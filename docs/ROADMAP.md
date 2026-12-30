# NOVA MOBILE OS — Roadmap

## 1.0 — NOVA Launcher foundation
- [x] Android project foundation (Kotlin + Jetpack Compose)
- [x] NOVA Blue home screen
- [x] Installed-app discovery and launch
- [x] App search and app drawer
- [x] Android 10+ baseline
- [x] GitHub Actions APK build workflow

## Pre-APK audit and quality gate
- [x] Technical audit report and release acceptance gates
- [x] Android backup and cleartext transport hardening
- [ ] Refactor MainActivity into feature packages and repositories
- [ ] Add unit tests, Compose smoke tests and Android lint to CI
- [ ] Verify GitHub Actions build and debug artifact

## 1.1 — Personalisation (Build 002)
- [x] Live home-screen clock and date
- [x] Favourite applications with persistent DataStore storage
- [x] Favourite-first home screen and complete app drawer
- [ ] Wallpapers and colour options
- [ ] User-selectable Portuguese, English and French
- [ ] Physical-device testing and accessibility review

## NOVA LIFE — Safety, Wellbeing, SOS, Climate and Wearables
- [x] Product architecture and privacy/safety boundaries documented
- [ ] NOVA Safety profile and trusted emergency contacts
- [ ] User-controlled safety check-in timer and escalation
- [ ] NOVA SOS preparation, confirmation and delivery-status workflow
- [ ] NOVA Wellbeing check-ins, hydration, movement and rest reminders
- [ ] NOVA Climate forecast interface, manual city selection and cache
- [ ] Wearable compatibility and connection-status screen
- [ ] Wear OS companion app, tiles and supported notifications
- [ ] Health Connect integration with explicit user authorisation
- [ ] Apple Watch companion assessment for separate iOS app

## NOVA differentiators — product capability track
- [ ] NOVA Smart Spaces with independent favourite sets
- [ ] NOVA Adaptive Home with responsive grid, icon size and wallpaper picker
- [x] NOVA Quick Panel with supported Android settings shortcuts
- [ ] NOVA Privacy Centre and local data controls
- [ ] NOVA Accessibility options and TalkBack review
- [ ] PT-PT, English and French resource-based localisation

## 1.2 — NOVA Smart Experience
- [ ] NOVA Search improvements
- [ ] Assistant entry point and safe integration contracts
- [ ] Weather and calendar widget integrations
- [ ] Performance and battery optimisation

## NOVA SYSTEM UPDATE
- [x] Update architecture and settings specification
- [ ] Settings screen with installed version and build number
- [ ] Persistent automatic-check, network and channel preferences
- [ ] Secure HTTPS release-manifest client
- [ ] Android Google Play in-app update integration
- [ ] Enterprise managed Google Play deployment
- [ ] iOS App Store update information and store hand-off
- [ ] Signed release pipeline, staged rollout and recovery testing

## NOVA DEVICE CONTROL — Financing and fleet management
- [x] Architecture and platform capability boundaries documented
- [ ] Creditor/store roles and tenant isolation
- [ ] Customer consent and signed-contract registry
- [ ] Device inventory with protected IMEI/serial fields
- [ ] Instalment schedule, payment ledger and receipts
- [ ] Notices, grace period and dispute workflow
- [ ] Auditable manager restriction request and approval workflow
- [ ] Android Enterprise / EMM integration pilot
- [ ] Apple Business / MDM capability assessment and pilot
- [ ] Angola and international SIM/eSIM compatibility catalogue
- [ ] Legal, privacy and security review before production enforcement

## Future platform work
A complete operating system or custom Android firmware is a separate phase requiring platform source, device-specific builds, signing, hardware validation and security review. NOVA Launcher remains an Android application running on Android.


## NOVA LIFE — estado de implementação (30-12-2026)

- [x] Painel NOVA LIFE integrado no launcher Android.
- [x] Contacto SOS local e preparação de SMS com confirmação do utilizador.
- [x] Atalhos nativos de segurança e privacidade.
- [x] Registo de bem-estar local.
- [x] Health Connect: leitura opcional de passos com permissão granular.
- [x] NOVA Climate: geocodificação e previsão Open-Meteo.
- [x] Módulo NOVA LIFE Watch para Wear OS, Data Layer, SOS/check-in e notificação no telefone com consentimento.
- [ ] Compilação verde e testes funcionais em telefone e relógio reais.
- [ ] Alertas climáticos oficiais, detecção de queda e automações de emergência: fora desta versão; exigem validação técnica, legal e operacional.

Detalhes e limitações: [NOVA LIFE Implementation 1.0](NOVA-LIFE-IMPLEMENTATION-1.0.md).
