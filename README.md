# NOVA MOBILE OS 1.0

NOVA MOBILE OS is an Android-based mobile experience, beginning with the NOVA Launcher: a premium, intelligent and multilingual home screen designed for Android 10 and newer.

## Build 001 — NOVA Launcher
- NOVA Blue visual identity and responsive home screen.
- Search and app drawer with installed Android applications.
- Launch installed apps using Android public package APIs.
- Launcher role support (Home / default launcher).
- Automated Android APK build using GitHub Actions.

## Build 003 — NOVA Experience (base técnica)
- Personalização local da cor de destaque e paletas do fundo do launcher.
- Preferências guardadas no dispositivo para 20 idiomas: Português, English, Français, Español, Deutsch, Italiano, Nederlands, Русский, 中文, 日本語, 한국어, العربية, हिन्दी, Kiswahili, Türkçe, Bahasa Indonesia, বাংলা, اردو, Українська e Polski. A tradução integral dos ecrãs continua em desenvolvimento.
- NOVA AI com pesquisa e abertura de aplicações instaladas e atalhos para Wi-Fi/Bluetooth; não depende de serviços externos e ainda não executa respostas generativas.
- Preferências de personalização aplicadas ao ecrã inicial sem recolha de dados pessoais.
- Versão Android actualizada para 1.0.3 (versionCode 4).

## Build 004 — conectividade até 5G
- Permissão Android ACCESS_NETWORK_STATE e leitura do transporte de rede activo através de ConnectivityManager.
- Ecrã Internet / 5G com estado de ligação validada, tipo de transporte e indicação de rede potencialmente medida.
- Compatibilidade com Wi-Fi, Ethernet e redes móveis disponibilizadas pelo Android; o NOVA não limita a geração móvel.
- Guia explica que o 5G depende de equipamento, SIM/eSIM, tarifário, cobertura e configuração da operadora.
- Não se promete nem força 5G: o sistema usa a ligação escolhida e disponibilizada pelo Android.

## Build 004 — configuração inicial e guia do utilizador
- Assistente de primeira configuração apresentado no primeiro arranque, com quatro etapas: boas-vindas, idioma, personalização e segurança/privacidade.
- Preferências de idioma, cor e fundo guardadas localmente.
- Guia de utilização acessível a partir do ecrã inicial, com instruções para launcher, atalhos, personalização, NOVA AI, NOVA LIFE, smartwatch, actualizações e privacidade.
- A configuração não activa permissões sensíveis automaticamente; as autorizações são pedidas ao utilizar cada função.

## Build 004 — consolidação de versão e idiomas
- Selector e persistência local de 20 preferências de idioma.
- Identificação visual e lógica de actualização alinhadas com 1.0.3 / versionCode 4.
- A tradução integral dos ecrãs e a aplicação imediata do idioma continuam pendentes; a lista de 20 idiomas não significa ainda localização completa.
- Não foi declarado APK validado: a compilação e os testes Android continuam por executar/confirmar.

## Technology
Kotlin · Jetpack Compose · Android SDK · Gradle · GitHub Actions

## Build
Open the project in Android Studio and run the `app` configuration, or start **Android APK Build** in GitHub Actions.

> NOVA Launcher is an application that runs on Android. It is not yet a replacement Android operating system or firmware.

See [Safety, Wellbeing, SOS, Climate and Wearables architecture](docs/SAFETY-WELLBEING-SOS-CLIMATE-WEARABLES.md).

## Cloud platform and regional CEO governance

A arquitectura aprovada adopta alojamento cloud, acesso global por países e administração regional do painel CEO. A visão CEO é global e agregada; administradores regionais e organizacionais ficam limitados ao seu âmbito. O desenho inclui API versionada, autenticação forte, isolamento multi-tenant, auditoria, ambientes separados e recuperação de desastres. Ver [Cloud Platform and Regional CEO Architecture 1.0](docs/CLOUD-PLATFORM-ARCHITECTURE-1.0.md).

## NOVA SHIELD · NOVA FAMILY · NOVA AI

A arquitectura de segurança e família inclui controlo parental, perfis familiares, convites, limites de utilização, permissões, consentimento, SOS, protecção do dispositivo, IA com minimização de dados e integrações autorizadas. As funções cloud de família e controlo parental remoto ainda dependem da implementação do backend e não devem ser confundidas com os contactos familiares actualmente guardados localmente. Ver [Security, Family and AI Architecture 1.0](docs/SECURITY-FAMILY-AI-ARCHITECTURE-1.0.md).

**Estado de implementação:** as duas arquitecturas estão versionadas no repositório. A implementação de serviços cloud, base de dados dedicada, consola CEO e sincronização familiar ainda exige escolha e provisionamento de um projecto cloud NOVA MOBILE próprio; não reutilizar credenciais nem a base de dados NOVA HOSPITAL ERP.

A fundação técnica foi acrescentada ao repositório: [modelo SQL inicial](backend/supabase/bootstrap/001_core_foundation.sql) e [contrato OpenAPI v1](backend/openapi/nova-mobile-v1.yaml). O SQL é um bootstrap de referência, ainda não aplicado a qualquer base de dados. A API usa um domínio provisório até existir provisionamento cloud e domínio oficial. Antes de executar o SQL, será feita revisão e validação de isolamento/RLS num projecto NOVA MOBILE dedicado.

## NOVA LIFE — Android 1.0

NOVA LIFE já tem uma primeira implementação Android com SOS assistido, contacto de confiança guardado localmente, atalhos de segurança/privacidade, registo de bem-estar, leitura opcional de passos via Health Connect, previsão meteorológica Open-Meteo e módulo companheiro Wear OS. Ver [documentação de implementação](docs/NOVA-LIFE-IMPLEMENTATION-1.0.md). A validação de compilação e testes em dispositivos reais continua obrigatória.

## NOVA SMART ECOSYSTEM 1.0 — especificação de expansão

Foi adicionada a arquitectura funcional para NOVA HOME, NOVA FAMILY, anti-roubo/Find My Phone, alertas residenciais, integrações Alexa/Smart TV/PC, finanças pessoais e Afrimoney, definições avançadas, Afri IA Endpoint Protection e ferramentas SIM Card. Ver [NOVA SMART ECOSYSTEM 1.0](docs/NOVA-SMART-ECOSYSTEM-1.0.md).

A especificação distingue funcionalidades que podem ser implementadas no Android das que dependem de APIs oficiais, sensores, fabricantes, operadoras ou parceiros. Não declara essas integrações como já activas nem substitui os testes de compilação e validação física.

## NOVA CONNECT — compatibilidade multioperadora

O NOVA MOBILE é concebido como produto comercial independente de operadora. A aplicação não deve impor bloqueio de rede nem privilegiar um operador específico.

### Requisitos funcionais
- Compatibilidade com telemóveis desbloqueados e com SIM/eSIM suportados pelo equipamento e pela versão Android.
- Utilização de cartões e redes de diferentes operadoras, incluindo Unitel, Africell e Movicel em Angola, quando suportados pelo dispositivo, bandas, SIM, tarifário, cobertura e estado comercial da rede.
- Suporte à selecção de SIM para chamadas, SMS e dados em equipamentos Dual SIM, respeitando as opções disponibilizadas pelo Android.
- Detecção e apresentação do estado de conectividade através das APIs públicas Android; não alterar APN, operador, roaming ou preferência de rede sem acção explícita do utilizador.
- Preparação para 2G/3G/4G/LTE/5G e evoluções futuras, sem prometer acesso a tecnologias que o modem, firmware, certificação, bandas ou operador não disponibilizem.
- Wi-Fi e Ethernet como meios alternativos de conectividade.
- Arquitectura extensível para roaming internacional e perfis eSIM, condicionada a suporte do fabricante e integração contratual/técnica com operadores ou fornecedores eSIM.

### Integrações comerciais com operadoras
A compatibilidade de rede não equivale a uma parceria comercial. Serviços como consulta de saldo, carregamentos, activação de pacotes, gestão de conta, VoLTE/VoWiFi, eSIM remoto e APIs de operador só serão disponibilizados através de APIs oficiais, acordos e credenciais autorizadas de cada operador. Não recolher PIN, OTP ou credenciais privadas do cliente.

### Princípio de neutralidade
A NOVA IA, NOVA SHIELD, NOVA FAMILY e restantes módulos devem funcionar sem dependência de uma operadora específica. A experiência NOVA não deve bloquear aplicações ou funcionalidades por causa do operador escolhido pelo utilizador.

### Mercado inicial e expansão
- Angola: validação de compatibilidade com Unitel, Africell e Movicel, sem pressupor que todos os serviços comerciais de cada operador estão integrados.
- Internacional: matriz de compatibilidade por país, operador, bandas de frequência, SIM/eSIM, roaming e funcionalidades efectivamente certificadas.
- Testes: validar chamadas, SMS, dados móveis, Dual SIM, alternância de dados, roaming e 4G/5G em dispositivos e cartões reais antes de declarar compatibilidade comercial.

A aplicação NOVA é uma camada de experiência Android; a selecção da rede e o acesso rádio continuam sob controlo do modem, Android, firmware, fabricante e operador. O NOVA não substitui a licença de operador nem cria cobertura de rede.
