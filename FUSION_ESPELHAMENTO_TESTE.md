# Central Fusion 1.14.0 — espelhamento sob demanda
Base estável validada pelo Tiago: Central Fusion 1.13.0 (branch fusion-v6-final, 53674d6ee33b0af260e4cc393221a1cd5d279bc2) + iMirror Android 5 v16 MediaBridge (branch fusion-v7-receiver-test, 62bafcc727c1765d62930cdad304e0c0bab19528). O receptor modificado **não muda** nesta versão.

## Mudança
- O mapa, animações e player continuam no mesmo lugar. O rodapé do mapa oferece dois atalhos: Buscar destino (Waze instalado no tablet) e Espelhar iPhone (AirPlay).
- O atalho Espelhar iPhone abre o iMirror selecionado sem reiniciar, parar áudio, alterar Wi-Fi Direct ou solicitar permissões novas. O retorno automático inicial ao painel não interfere quando o usuário abre expressamente o receptor. A seleção do dispositivo para espelhar é feita pelo próprio iPhone; Android não inicia a captura do iPhone por conta própria.
- O espelhamento usa a tela do iMirror em tamanho integral; não incorpora uma janela do iPhone no mapa compacto. Para retornar, encerre o espelhamento no iPhone e pressione Home no tablet se necessário.
- A alteração mantém o modo AirPlay, controle SYNC, bloqueio de player local, sessão de mídia e ECO já existentes.

## Validação no tablet (carro estacionado)
1. Antes de atualizar, conserve o APK 1.13.0 e as configurações de AirPlay e acesso à mídia. Não desinstale o iMirror MediaBridge. Se o Android acusar assinatura incompatível, pare: reinstalar a Central pode apagar preferências e exigir reconfigurar AirPlay e acesso à mídia.
2. Confirme inicialização, Wi-Fi Direct e Spotify com capa e comandos do volante/SYNC e painel.
3. Toque no atalho Espelhar iPhone e selecione a saída de espelhamento na Central de Controle do iPhone. Abra Waze/Google Maps em paisagem. Confirme vídeo e música; teste bloqueio do iPhone como na versão anterior.
4. Encerre o espelhamento no iPhone, use Home no tablet se necessário e confirme a volta do painel e controles.
5. Ligue e desligue duas vezes, incluindo o teste sem acionar o espelhamento. A limitação anterior do iPhone bloqueado na retomada automática de áudio não foi modificada.
A compilação verifica o APK, não a operação física do atalho ou a reconexão do iPhone.
