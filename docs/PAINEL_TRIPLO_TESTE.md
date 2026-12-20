# Central Fusion 1.11.0 — painel triplo experimental

Base preservada: `fusion-v3-airplay-livre`, commit a1dcc951fb2db859acdc649c3d16be4afc996454 (versão 1.10.6, já testada por Tiago no Fusion 2014). Nova branch: `fusion-v4-painel-triplo`, versionCode 32. O receptor externo iMirror v16 continua sendo o mesmo instalado no tablet.

## Alterações
- Tela única em paisagem: mapa OSM/osmdroid à esquerda, painel de áudio ao centro e imagem animada do Fusion à direita. Atalhos anteriores e comandos de voz preservados.
- Mapa com GPS real, opção de buscar destino que abre o Waze pelo fluxo já existente. Velocidade somente com uma leitura recente de GPS. Mapa em rede normal e cache durante Wi-Fi Direct. O cache local pode não conter ruas da região; não é um mapa regional offline completo nem navegação curva a curva integrada.
- Painel de áudio tenta ler a sessão Android do receptor escolhido (nome da faixa, artista, capa, duração e andamento, somente quando disponíveis). O acesso a notificações é opcional e precisa ser autorizado pelo usuário; a classe de serviço não analisa nem envia conteúdo de notificações.
- Quatro botões de mídia. Com AirPlay, enviam comandos somente ao MediaController do receptor; caso não haja sessão, orientam a usar o volante ou abrir o receptor. O iMirror atual pode não publicar uma sessão Android, portanto capa, progresso e comandos no painel NÃO estão garantidos. O app iMirror continua acessível.
- O modo AirPlay não retoma mais o player genérico do tablet na ignição. Ao iniciar o receptor, tenta parar apenas os players nativos conhecidos (Samsung/Android Music), sem desinstalar ou desabilitar. A automação do iPhone é a responsável pela retomada do Spotify. Controles físicos e outros players ainda exigem teste.
- Retorno automático ao painel 6,5 s após abertura do receptor. Pode ser desmarcado em Spotify → Voltar ao painel após iniciar o receptor, se o iMirror não mantiver áudio ou comandos físicos em segundo plano.
- Linhas luminosas discretas na vinheta de entrada e, se o painel estiver em primeiro plano, na saída; mantém os ativos Ford/Fusion já presentes.

## Compilar
O workflow agora compila automaticamente os pushes na branch de teste. Também pode executar GitHub → Actions → Build Central Lite APK → Run workflow → branch `fusion-v4-painel-triplo`. O artefato é `CentralFusion-v1.11.0-painel-triplo-SM-T280`; verifique a branch e o commit no run. O APK contém versionName 1.11.0-painel-triplo-test.

## Checklist do teste (carro estacionado)
1. Não desinstale o iMirror nem altere o nome Pratik AirPlay ou a automação do iPhone (Wi-Fi Direct → 15 s → Pratik AirPlay → Reproduzir no iPhone).
2. Atualize Central Lite se Android aceitar a assinatura. Confira os três painéis, GPS, atalhos e a configuração do receptor.
3. Desligue e ligue o carro com iPhone bloqueado: confirme SYNC, Wi-Fi Direct, receptor, retorno ao painel e Spotify sem intervenção.
4. Teste anterior, próxima, play e pause na SYNC/volante e no painel. Verifique ausência de música local simultânea. Abra o receptor para comparar se necessário.
5. Se desejar testar sessão e capa no painel, toque Ativar acesso à mídia e conceda voluntariamente a permissão. Se não aparecer faixa, o iMirror pode não publicar MediaSession; mande print do painel e do receptor em reprodução.
6. Se áudio ou volante não funcionarem com receptor em segundo plano, desmarque Voltar ao painel após iniciar o receptor no menu Spotify, repita a ignição, e preserve a experiência validada.
7. Teste o mapa em Wi-Fi normal e no grupo DIRECT. Em DIRECT sem internet só as áreas já em cache aparecem. O botão Destino abre o Waze; o Waze pode requerer acesso à internet para buscar/rotear.
8. Repita desligamento/religamento pelo menos três vezes e confirme que tela, Wi-Fi e GPS entram em repouso.

## Validação e retorno
Código Java analisado com parser JDK, fonte Java 8; XML lido localmente. A compilação Android e os testes no tablet não foram feitos no ambiente local. Para retornar ao código conhecido use a branch fusion-v3-airplay-livre. Android normalmente não aceita downgrade de versionCode por instalação comum; não desinstale sem salvar ajustes. Se for necessário, recompile o código anterior com versionCode superior ou siga procedimento de atualização/rollback compatível com sua assinatura.
