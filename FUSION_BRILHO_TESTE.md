# Central Fusion 1.15.2 — recuperação Spotify / AirPlay
Base: 1.15.1, com layout aprovado, espelhamento e barra de brilho. Receptor validado permanece iMirror Android5 v16 MediaBridge (sem alteração no APK do receptor).

## Diagnóstico
- O modo AirPlay era inicialmente OFF na instalação sem preferências. Ao reinstalar devido a divergência de assinatura, podia perder configuração, sem criar a rede DIRECT.
- O código rejeitava qualquer grupo existente no Android, inclusive um grupo proprietário que poderia reutilizar. Isso podia prender novas tentativas.
- apOwned era um estado local, sem verificação real regular; uma perda de grupo durante a sessão podia impedir a reconexão.
- Não há logs físicos do tablet. Esses são defeitos identificáveis no código, não confirmação da causa física.

## Alterações
- Instalação limpa com iMirror presente configura AirPlay automaticamente; opção explicitamente desativada permanece respeitada.
- O grupo proprietário válido existente é adotado e mantém SSID/senha. A Central não interrompe um receptor que está em execução só porque voltou do espelhamento.
- Monitor de Wi-Fi Direct ligado ao ciclo SYNC existente: reconsulta grupo real; recupera perda confirmada; três tentativas seguidas de intervalo de recuperação; não reinicia por ausência de cliente ou de música.
- Se o grupo estiver ativo e o serviço iMirror comprovadamente ausente em duas consultas, sem sessão de mídia e com o painel em primeiro plano, tenta iniciar o receptor. Não reinicia durante espelhamento.
- "Reconectar Spotify": reativa o modo, cria grupo ausente ou oferece reiniciar apenas o receptor (com confirmação) mantendo o grupo válido.
- Em ECO, o caminho existente encerra a rede e o receptor. O monitor não liga a rede com carro estacionado.
- Se Android recriar a Activity durante espelhamento com SYNC conectado, preserva o grupo vivo para adoção ao voltar.
- Preservados: animações, barra deslizante 5–100%, brilho memorizado, controle de mídia restrito ao receptor, SYNC, GPS, integração de carga e ECO.
- iOS controla a seleção de destino AirPlay. Se a rede DIRECT mudar por decisão do firmware, verifique a nova rede/senha e ajuste o gatilho de Wi-Fi do Atalhos. Não altere o destino Pratik AirPlay ou os 15 segundos já configurados se estiverem corretos.

## Testes de aceitação no carro parado
1. Antes de instalar, anote a rede DIRECT e a senha atual na opção Spotify / AirPlay e preserve ajustes. Não desinstale o receptor iMirror MediaBridge. Se a instalação da Central não puder ocorrer por assinatura, confirme antes de remover; uma reinstalação pode exigir conceder novamente acesso à mídia, launcher padrão e Magisk.
2. Ligue o carro; aguarde SYNC, DIRECT, entrada automática do iPhone e início por Atalhos. Confira se SSID permanece o mesmo. Teste também conexão manual com a rede indicada na Central.
3. Confira áudio somente do Spotify, título/capa e controles anterior, próximo, pause/play pelo tablet, volante e SYNC.
4. Sem desligar Wi-Fi, abra Espelhar iPhone, inicie e encerre o espelhamento pela Central de Controle do iPhone. Use Home no tablet, confirme DIRECT permanece; selecione Pratik AirPlay se o iOS não restaurar automaticamente a saída. Confira Spotify e os comandos. Repita 3 vezes.
5. Em caso de falha, use "Reconectar Spotify" na tela ou menu. Quando rede já ativa, confirme reiniciar apenas o receptor após parar espelhamento. Verifique SSID no diálogo.
6. Escolha brilho, desligue o carro e aguarde ECO, confira rede desligada e tela em descanso. Religue e confirme brilho, DIRECT, automação e Spotify. Repita 3 vezes (iPhone bloqueado e desbloqueado).
7. Se falhar, informe texto Estado / AirPlay do menu e se rede DIRECT aparece no iPhone. Não envie senha.

Compilação/assinatura verificadas em CI; funcionamento físico e comportamento do iOS dependem do teste no tablet.
