# Central Fusion 1.15.1 — controle deslizante de brilho

Base: 1.15.0 (fusion-v9-brightness); versão 1.13.0 foi validada no Galaxy Tab A SM-T280 com o receptor Android5 v16 MediaBridge. Não modificar o iMirror nem as automações do iPhone durante este teste.

## Novidades
- Rodapé direito: destino (Waze) e espelhar iPhone. Barra deslizante de brilho no canto superior direito, abaixo do relógio.
- Toque ou arraste na barra para ajustar de 5–100%. A tela responde durante o gesto; ao soltar, salva o valor e aplica o ajuste global. Antes do primeiro toque, o brilho atual do Android é respeitado.
- A Central mantém o último ajuste escolhido em preferências; tenta aplicar também ao sistema (WRITE_SETTINGS) para GPS/iMirror. O primeiro ajuste coloca o brilho global no modo manual. Se o sistema negar, o ajuste local continua e um aviso informa a limitação.
- ECO mantém o escurecimento temporário e o desligamento existentes, sem gravar o brilho de estacionamento como preferência. Ao retornar, restaura o ajuste de condução.
- O atalho abre o receptor já instalado, sem reiniciá-lo. O iPhone inicia o espelhamento pela Central de Controle; Home retorna à Central.

## Teste no carro parado
1. Confirme a instalação da Central, acesso à mídia, iMirror v16 e preferência de AirPlay. Não remova o receptor. Se a assinatura do APK impedir a atualização, preserve as configurações antes de desinstalar qualquer app.
2. Ligue o carro, confirme conexão SYNC, Wi-Fi Direct, iPhone e receptor. Confirme Spotify, capa, título, play/pause, próxima/anterior no tablet, volante e SYNC com uma única fonte de áudio.
3. Arraste e toque em diferentes pontos da barra de brilho, confira mudança real e percentual. Confira a posição abaixo do relógio e a área de toque. Teste limites 5% e 100%, depois escolha um valor confortável.
4. Abra Espelhar iPhone. Selecione o receptor na Central de Controle do iPhone. Confira brilho no Waze/GPS e retorno à Central via Home, sem reiniciar o receptor.
5. Desligue o carro e aguarde ECO. Religue, confira brilho lembrado e reconexão. Desbloqueie o iPhone se necessário, como nos testes anteriores.
6. Confirme mapa, animação do Fusion, linha luminosa e comandos de mídia. Teste a tela com o carro parado de dia e de noite.

A compilação e a assinatura serão verificadas pelo GitHub Actions. A validação do comportamento físico requer teste no tablet.
