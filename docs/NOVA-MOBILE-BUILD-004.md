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

## Configuração inicial e guia do utilizador
- Novo assistente de primeira configuração apresentado quando a preferência first_setup_completed ainda não está marcada.
- Quatro etapas: boas-vindas, idioma preferido, personalização de cor/fundo e explicação de segurança/privacidade.
- As preferências são guardadas localmente em SharedPreferences.
- O guia de utilização fica acessível no ecrã inicial e descreve as principais funções e limitações reais.
- O utilizador pode concluir sem conceder permissões sensíveis; Health Connect, notificações e integrações são opcionais e pedidas quando utilizadas.
- A configuração inicial só é apresentada uma vez após conclusão; o guia continua acessível posteriormente.

## Validação pendente
O código foi publicado na branch main. Não existe ainda confirmação de compilação CI/APK para estes commits. É necessário executar o workflow Android e corrigir eventuais erros antes de distribuir.

## Conectividade Internet até 5G
- Manifesto Android declara INTERNET e ACCESS_NETWORK_STATE.
- NovaNetworkScreen consulta o transporte activo com ConnectivityManager e NetworkCapabilities, actualizando o estado periodicamente.
- Apresenta Wi-Fi, rede móvel, Ethernet ou outra ligação, acesso validado pelo Android e indicação de rede potencialmente medida.
- O launcher não restringe a geração da rede móvel e utiliza a conectividade disponibilizada pelo sistema Android, incluindo 5G quando suportado.
- O guia esclarece os requisitos externos para 5G: equipamento, SIM/eSIM, tarifário, cobertura e configuração da operadora.
- Não foi adicionada permissão READ_PHONE_STATE; a aplicação não recolhe identificadores nem informação telefónica sensível.
- A tecnologia exacta 2G/3G/4G/5G não é inferida quando o Android não a disponibiliza através de permissões não sensíveis.

## Validação
Alterações publicadas na branch main. A compilação e testes em aparelho 5G real continuam pendentes; a compatibilidade efectiva depende do dispositivo e da operadora.
