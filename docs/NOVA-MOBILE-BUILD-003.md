# NOVA MOBILE OS — Build 003

Data: 30-12-2026

## Implementado

### NOVA PERSONALIZE
- Escolha de cinco cores de destaque.
- Quatro paletas de fundo para o ecrã inicial.
- Preferências persistentes no armazenamento privado da aplicação.
- Controlos para mostrar/ocultar o relógio/data e os atalhos rápidos.
- Preferência de idioma guardada com 20 opções: Português, English, Français, Español, Deutsch, Italiano, Nederlands, Русский, 中文, 日本語, 한국어, العربية, हिन्दी, Kiswahili, Türkçe, Bahasa Indonesia, বাংলা, اردو, Українська e Polski.

### NOVA AI — assistente local inicial
- Pesquisa de aplicações instaladas pelo nome.
- Abertura de aplicações através das APIs públicas do Android.
- Atalhos para as definições de Wi-Fi e Bluetooth.
- Não recolhe nem envia o texto de pesquisa para servidores.
- Não é ainda um modelo generativo nem um assistente ligado à nuvem.

## Limitações conhecidas
- As 20 preferências de idioma são guardadas, mas a tradução integral de todos os ecrãs ainda não está concluída.
- As paletas são fundos de cor, não fotografias escolhidas pelo utilizador.
- Os widgets são componentes do launcher; não são ainda widgets de sistema Android colocáveis no ecrã de outros launchers.
- O assistente executa pesquisa e acções locais limitadas; não controla funções protegidas do sistema nem executa comandos arbitrários.

## Validação obrigatória
- Executar :app:testDebugUnitTest, :app:lintDebug, :wear:lintDebug, :app:assembleDebug e :wear:assembleDebug.
- Confirmar instalação e abertura em Android 10 ou superior.
- Confirmar persistência das preferências após fechar e reabrir a aplicação.
- Testar permissões e abertura de definições em dispositivos de diferentes fabricantes.
- Não considerar o Build 003 validado até o GitHub Actions concluir com sucesso e os APKs serem instalados num dispositivo real.
