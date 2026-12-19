# Central Fusion 1.10.6 — AirPlay livre (experimento)

## Objetivo
Testar a recepção de áudio de um iPhone no SM-T280 com Android 5.1.1, por meio do grupo Wi-Fi Direct já funcional, sem o aviso de avaliação do AirReceiverLite.

## Receptor externo (não incluído no APK Central Fusion)
- Projeto: https://github.com/inqstv/imirror-firetv-android5
- Revisão avaliada: cc402502ecdb1d7cc6546148cf2081dc095ba2b5
- APK informado pelo autor: https://github.com/inqstv/imirror-firetv-android5/blob/cc402502ecdb1d7cc6546148cf2081dc095ba2b5/release/iMirror-android5-v16.apk
- Pacote esperado: dev.imirror.receiver (o projeto upstream usa esse identificador, assim como os caminhos dos patches).
- Licença do receptor: GPL-3.0. É um aplicativo independente; este repositório não redistribui o binário ou o código do receptor.
- A versão adaptada declara testes em Android 5.1.1 num Fire TV de 32 bits, com áudio, metadados e comandos DACP. O APK de terceiros não foi inspecionado nem executado por nós; a compatibilidade com o Samsung e o iPhone ainda é uma hipótese de teste.

## Compilar
Actions → Build Central Lite APK → Run workflow → fusion-v3-airplay-livre. O código não altera as branches main ou fusion-v2-teste. O versionCode é 31.

## Testar (carro estacionado)
1. Instalar/atualizar Central Fusion com o APK gerado. Não desinstalar a versão anterior se o Android aceitar a atualização normalmente.
2. Instalar opcionalmente o iMirror Android 5 v16 da revisão acima. Verificar procedência e permissões; não instalar se não confiar no autor ou se o sistema apontar risco.
3. Com o SYNC ativo, entrar em Spotify → RECEPTOR; escolher iMirror (livre). Caso não esteja instalado, continuar com AirReceiverLite.
4. O Central reinicia o receptor escolhido somente após confirmar o Wi-Fi Direct e tenta encerrar o outro receptor para evitar conflito de portas. Não ativar inicialização automática independente dos dois receptores.
5. No iPhone, confirmar a conexão com a rede DIRECT do tablet. Abrir a central de controle do áudio, verificar se o iMirror aparece como saída, selecionar e reproduzir o Spotify.
6. Testar áudio/capa, Play, Pause, Anterior/Próxima, perda e retorno do Wi-Fi Direct (ignição) e estacionamento. Os controles de mídia do Central ainda dependem de o receptor encaminhar os comandos; o encaminhamento não está validado.
7. Se necessário, ajustar o destino de reprodução na automação do iPhone para o novo nome do receptor e deixar alguns segundos para ele ficar disponível. A seleção automática pelo iOS não está garantida.
8. Para voltar ao receptor anterior, selecionar AirReceiverLite em Spotify → RECEPTOR. O código das versões anteriores está preservado nas respectivas branches.

## Validação
A sintaxe Java foi analisada localmente. A compilação Android do APK e o teste físico permanecem pendentes. Este é um protótipo de integração com um receptor externo, não uma implementação nativa do protocolo AirPlay.
