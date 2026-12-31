# NOVA SMART ECOSYSTEM 1.0

## Objectivo
Expandir o NOVA MOBILE OS 1.0, preservando o NOVA Launcher, o assistente de primeira configuração, as 20 preferências de idioma e a compatibilidade Android existente. Esta especificação define a arquitectura de integração; cada capacidade só deve ser anunciada como funcional depois de implementação, testes e validação no dispositivo.

## 1. Centro NOVA Smart
Painel único para estado e atalhos de:
- Segurança residencial e videovigilância.
- Dispositivos domésticos e multimédia.
- Minha Família e localização partilhada.
- Segurança do telefone e localização do dispositivo.
- Finanças pessoais e integração Afrimoney.
- Estado de SIM, rede móvel, Wi-Fi, Bluetooth e ponto de acesso.

## 2. NOVA HOME — segurança residencial
- Associar câmaras IP/NVR compatíveis através de protocolos e APIs documentados (por exemplo ONVIF/RTSP quando suportados pelo fabricante).
- Visualização de câmaras, estado online/offline, eventos e gravações autorizadas.
- Detecção de movimento/intrusão e alertas configuráveis.
- Sensores de fumo, calor e gás compatíveis; alertas locais e remotos.
- Rotinas e automações dependentes do equipamento, sem presumir que o telefone consegue accionar directamente válvulas ou alarmes.
- Alexa e outros ecossistemas por integração oficial OAuth/API; nunca guardar palavras-passe de terceiros em texto simples.
- TV Smart e PC: controlo apenas quando o fabricante disponibilizar API, casting ou protocolo compatível.

### Reconhecimento facial e acesso residencial
- Funcionalidade opcional e desactivada por defeito.
- Exigir consentimento informado dos adultos, base legal e política de retenção; disponibilizar alternativa por PIN/cartão/chave.
- Não permitir que uma correspondência facial, isoladamente, destranque uma porta. Exigir segundo factor e confirmação local.
- Registar acessos com data, dispositivo e responsável, sem expor imagens a utilizadores não autorizados.
- Cadastro de parentes/visitantes com permissões limitadas, validade, revogação imediata e histórico auditável.
- Não recolher nem conservar modelos biométricos na nuvem sem avaliação legal e de segurança específica.

## 3. NOVA FAMILY
- Convites de familiares com aceitação explícita e revogável.
- Partilha de localização em tempo real apenas para membros que a activem; para menores, gestão pelo responsável legal, de acordo com a lei aplicável.
- Locais frequentes e alertas de chegada/saída configuráveis, com minimização de dados.
- SOS, alerta de perigo e partilha temporária da localização.
- Histórico de localização limitado por prazo configurável; transparência sobre quem pode consultar.
- Notificações de segurança não devem permitir vigilância secreta ou activação remota invisível.

## 4. NOVA DEVICE GUARD — anti-roubo e Find My Phone
- Localização do próprio dispositivo através de conta autenticada e permissões Android.
- Marcar como perdido, emitir som, bloquear e mostrar contacto de recuperação, quando suportado pelo Android e pelo fabricante.
- Protecção de conta, alertas de novo SIM/remoção de SIM quando tecnicamente disponível e registo de eventos.
- Apagamento remoto apenas com confirmação forte e aviso claro; nunca executar acções destrutivas automaticamente.
- Não prometer localização quando o telefone estiver desligado, sem bateria, sem rede ou sem permissões.

## 5. NOVA ALERT — intrusão, fogo e gás
- Alertas de intrusão, fumo, calor e gás recebidos de sensores certificados/compatíveis.
- Sirene/actuadores apenas por integração autorizada com o hub ou controlador do fabricante.
- Chamadas de emergência: não efectuar chamadas automáticas para 111 até confirmar oficialmente que o número e o procedimento são apropriados para o tipo de emergência e jurisdição. Usar primeiro alerta sonoro, notificação e botão de chamada com confirmação do utilizador.
- Não substituir detectores certificados nem sistemas profissionais de alarme.

## 6. NOVA FINANCE — gestão pessoal e Afrimoney
- Registo de despesas, receitas, orçamento, categorias, subscrições e alertas de gastos.
- Visão de pagamentos e movimentos importados, com indicação clara da origem.
- Integração Afrimoney apenas através de API/parceria oficial e credenciais autorizadas. Até existir acesso oficial, permitir registo manual ou importação de extractos suportados.
- Não armazenar PIN, OTP, palavra-passe ou credenciais de carteira móvel.
- Confirmação explícita antes de qualquer transferência, pagamento ou operação financeira; o módulo inicial é de consulta e gestão, não de movimentação automática.
- Publicidade e pop-ups: controlo de notificações, permissões e diagnóstico de anúncios intrusivos; não interceptar tráfego de outras aplicações nem prometer bloquear anúncios de terceiros sem suporte do sistema.

## 7. NOVA SETTINGS — definições organizadas
Criar categorias de navegação:
1. Acerca do telefone: versão, build, estado, actualizações e informação legal.
2. Rede móvel: SIM/eSIM, operadora, dados móveis, roaming e preferências de rede, conforme permissões Android.
3. Wi-Fi.
4. Bluetooth.
5. Ponto de acesso e partilha.
6. Mais modos de ligação: NFC, USB, casting e outros, apenas quando o hardware suportar.
7. Imagens, estilo e fundo.
8. SIM, chamadas e vibração.
9. Ecrã e barra dinâmica.
10. Notificações.
11. Bateria inteligente.
12. Segurança e privacidade.
13. Backup e restauro: imagens, contactos, histórico de chamadas e SMS, sujeito a permissões, restrições da Play Store e cifragem. A ligação a NOVA FAMILY não concede acesso automático aos dados de outros membros.
14. Armazenamento.
15. Aplicações e permissões.
16. Localização.
17. Acessibilidade.
18. Agendar ligar/desligar: mostrar apenas se o fabricante/Android permitir; uma aplicação comum não pode garantir ligar o telefone desligado.
19. Bem-estar e segurança física.
20. Aplicações do sistema.
21. NOVA IA.
22. Ferramentas SIM Card.

As páginas devem encaminhar para as definições nativas Android sempre que uma aplicação de terceiros não tenha permissão para alterar a configuração directamente.

## 8. NOVA AI e Afri IA Endpoint Protection
- Assistente contextual para encontrar definições, explicar alertas e orientar o utilizador.
- Protecção de links suspeitos, análise de ficheiros escolhidos pelo utilizador, reputação de domínios e avisos anti-phishing.
- Actualizações de listas de ameaças assinadas, verificação de integridade e telemetria mínima e opt-in.
- Não alegar protecção antivírus total, controlo de kernel ou bloqueio de todas as ameaças num launcher Android.
- Não ler mensagens, ficheiros ou tráfego privado sem autorização e finalidade clara.

## 9. Smartwatch e Smart TV
- Wear OS: notificações, SOS, estado de bem-estar e partilha de localização autorizada, através de APIs oficiais.
- Outros relógios: compatibilidade condicionada às SDKs/APIs do fabricante.
- Smart TV: app/companion para Android TV/Google TV primeiro; outras plataformas dependem dos kits de desenvolvimento dos fabricantes.
- Sincronização segura por conta, emparelhamento e consentimento; revogar dispositivos a qualquer momento.

## 10. Ferramentas SIM Card
- Estado do SIM, operadora, sinal, tipo de rede e slots disponíveis.
- Gestão de preferências de dados/chamadas através das páginas de sistema.
- Compatibilidade eSIM apenas em dispositivos e operadoras que a suportem.
- Não copiar contactos/SMS do SIM sem autorização do utilizador.

## 11. Arquitectura recomendada
- Android app modular: home, settings, home security, family, device guard, finance, AI protection e companion.
- Camada de integração por adaptadores para fabricantes, câmaras, hubs, wearables e carteiras móveis.
- Backend opcional para conta, sincronização cifrada, notificações e dispositivos; separar dados por utilizador e família.
- OAuth/PKCE quando aplicável, TLS, cifragem em repouso, gestão de chaves, controlo de sessão, RBAC, logs de auditoria e revogação de dispositivos.
- Segredos apenas no backend seguro; nunca embutir tokens privados no APK.
- Permissões Android pedidas no momento de uso, com explicação, alternativa e revogação.

## 12. Fases de implementação
- Fase A — fundação: navegação, modelos de dados locais, permissões, painel NOVA Smart e páginas de definições.
- Fase B — capacidades no dispositivo: Device Guard, SIM/network status, notificações, backup permitido e NOVA AI local.
- Fase C — integrações: câmaras/hubs, Alexa, TV, PC, wearables e Afrimoney após credenciais e documentação oficiais.
- Fase D — NOVA FAMILY: convites, consentimento, localização partilhada, geofencing e SOS.
- Fase E — segurança, testes de compatibilidade, privacidade, acessibilidade, consumo de bateria e homologação.

## 13. Critérios de aceitação
- Nenhuma permissão sensível é activada silenciosamente.
- O utilizador vê e revoga os membros, dispositivos e integrações ligados.
- Dados familiares e biométricos têm acesso mínimo e retenção limitada.
- Operações financeiras exigem confirmação.
- Alertas críticos são testados com sensores reais e procedimentos locais verificados.
- Funcionalidades dependentes de hardware/API são identificadas como “não suportadas” quando necessário.
- Build Android e testes automatizados passam antes de publicar APK; teste físico obrigatório antes de declarar produção.
