# NOVA LIFE — Implementação Android 1.0

Data: 30-12-2026

## Entregue no código

### NOVA SOS
- Guarda localmente um contacto de confiança (nome e número).
- Prepara uma mensagem SMS através da aplicação de mensagens do Android.
- O utilizador revê e envia a mensagem; o NOVA não envia SMS silenciosamente nem garante entrega.
- O marcador nativo permanece disponível como alternativa.

### NOVA SAFETY
- Atalhos para as definições nativas de segurança e privacidade do Android.
- Sem recolha oculta de localização, áudio, vídeo ou actividade.

### NOVA WELLBEING
- Registo voluntário do estado diário guardado localmente.
- Integração Health Connect para leitura de passos do dia, solicitando apenas a permissão READ_STEPS.
- Os dados são lidos no dispositivo e não são enviados para servidores NOVA.

### NOVA CLIMATE
- Pesquisa de cidade através da geocodificação Open-Meteo.
- Consulta de temperatura actual, sensação térmica, humidade, vento e máxima/mínima do dia.
- Mostra a hora da observação e identifica o fornecedor.
- Sem alertas meteorológicos oficiais; o utilizador deve consultar as autoridades locais em situações de risco.

### NOVA WEARABLE — Wear OS
- Novo módulo Android independente em `:wear`, com o mesmo package name da aplicação móvel para cumprir a segurança da Data Layer.
- O módulo é declarado como não autónomo e requer a aplicação NOVA MOBILE no telefone. A distribuição final deverá manter a mesma chave de assinatura nos dois dispositivos.
- Estado de ligação com telefone emparelhado.
- Acção SOS no relógio: envia um evento pelo Wear OS Data Layer e abre o marcador nativo disponível.
- Acção “Estou bem”: envia um check-in ao telefone.
- O telefone regista o evento recebido. Para pedidos SOS, apresenta notificação local quando o utilizador concedeu permissão.
- O SOS não faz chamadas automáticas nem envia SMS sem confirmação do utilizador.

## Limitações e condições para produção
- O módulo de relógio é destinado a Wear OS emparelhado com Android. Apple Watch e relógios proprietários exigem aplicações/SDKs próprios.
- A integração Health Connect depende da disponibilidade do fornecedor no dispositivo e da autorização do utilizador. A versão actual lê apenas passos.
- A previsão Open-Meteo necessita de Internet. Antes de distribuição comercial, confirmar as condições/licença e plano de utilização aplicáveis ao produto.
- Não estão implementados: detecção automática de queda, chamada automática para emergência, partilha de localização em segundo plano, alertas meteorológicos oficiais, monitorização clínica, integração com operadoras ou compatibilidade universal com smartwatches.
- Os alertas SOS do relógio dependem da ligação Data Layer, da aplicação instalada nos dois dispositivos e da permissão de notificações no telefone.

## Verificações obrigatórias
- Compilar e executar `:app:lintDebug`, `:wear:lintDebug`, `:app:testDebugUnitTest`, `:app:assembleDebug` e `:wear:assembleDebug`.
- Testar num telefone Android real com e sem Health Connect.
- Testar em emulador/dispositivo Wear OS emparelhado.
- Testar permissões negadas, ausência de rede, cidade não encontrada, ausência de aplicação SMS e notificações desactivadas.
- Não publicar como funcionalidade de emergência certificada antes de testes de campo, revisão jurídica e validação dos números/serviços locais.
