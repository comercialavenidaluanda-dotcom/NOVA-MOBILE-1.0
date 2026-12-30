# NOVA MOBILE OS — Build 004

## Identificação
- Produto: NOVA MOBILE OS / NOVA Launcher
- Versão Android: 1.0.3
- versionCode: 4
- SDK mínimo: Android 10 (API 29)
- Branch: main

## Conteúdo consolidado
- Personalização local do launcher (cor, fundo e widgets internos).
- NOVA AI local: pesquisa e abertura de aplicações instaladas e atalhos para definições Wi-Fi/Bluetooth.
- Selector de 20 preferências de idioma, guardadas localmente no dispositivo.
- Ecrã de actualização e manifesto com versão 1.0.3 / versionCode 4.
- Identificação da versão no launcher e no ecrã de definições alinhada com Build 004.

## Limitações verificadas
- A selecção de idioma ainda não traduz integralmente a interface nem aplica uma localização Android completa.
- Os widgets de relógio e atalhos são componentes internos do launcher, não widgets Android independentes.
- NOVA AI ainda não é um modelo generativo nem utiliza serviços de IA na nuvem.
- A consulta do manifesto não instala automaticamente um APK.
- A compilação, assinatura, instalação e testes em dispositivos reais têm de ser confirmados antes de declarar o APK pronto.

## Próxima etapa técnica
Implementar localização Android real para os 20 idiomas, incluindo persistência/aplicação imediata, recursos de tradução por ecrã, suporte RTL para árabe e urdu, fallback linguístico e testes de configuração. Depois executar build Android e corrigir os erros reportados pelo CI.
