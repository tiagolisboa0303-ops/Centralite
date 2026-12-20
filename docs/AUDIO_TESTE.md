# Central Fusion 1.12.0 — Audio

Protótipo de tela única dedicado à reprodução do iPhone via AirPlay. Base: versão 1.11.0-painel-triplo-test (branch fusion-v4-painel-triplo), cujo acesso à capa e ao nome da música foi confirmado por Tiago no tablet.

## Alterações
- Interface em paisagem com capa real em destaque, faixa e artista, barra de progresso (somente se o receptor informar posição e duração), relógio e status de conexão.
- Quatro botões geométricos, com áreas de toque separadas para anterior, reproduzir, pausar e próxima. A cor de destaque depende do estado reportado pelo receptor.
- Fundo grafite com iluminação azul discreta; preserva os ativos e a vinheta Ford de entrada e saída. Não é uma cópia da interface do Spotify ou do CarPlay.
- Remove o mapa embutido e o painel do carro; sem instanciar osmdroid, sem biblioteca osmdroid no APK e sem iniciar a animação contínua da imagem do carro.
- Menu acessível: ajustes AirPlay, abrir receptor, permissão voluntária de mídia, reconectar SYNC, Wi-Fi, Bluetooth, voz, aplicativos e configurações do tablet. Apps de navegação instalados continuam disponíveis na lista de aplicativos.
- Preserva identificação do pacote com.centrallite.dashboard, ReceiverSessionAccess, seleção de sessão por pacote, proteção contra comandos genéricos ao player nativo, inicialização do Wi-Fi Direct, reinício do receptor e controle de carregamento/repouso já existente.
- Não altera o nome Pratik AirPlay nem a automação do iPhone.

## Testes
1. Instale a atualização sem apagar o iMirror, se a assinatura permitir. Não desinstale sem verificar como recuperar as configurações.
2. Com o carro estacionado, confirme conexão automática e retorno ao player; confira capa, nome, artista e tempo reais.
3. Verifique as quatro teclas do painel e os comandos do volante/SYNC; confirme que o player nativo não toca junto.
4. Confira o Menu e a abertura do receptor. Se o iMirror precisar ficar em primeiro plano, desmarque o retorno automático ao painel na configuração AirPlay.
5. Repita três ciclos de ignição/repouso para confirmar que a automação e o desligamento continuam funcionando.
6. Envie uma foto da tela real para verificar proporções, contraste e legibilidade.

Java 8: sintaxe verificada localmente. A compilação Android é feita no GitHub Actions. O novo visual e seu funcionamento no dispositivo precisam ser validados fisicamente.
