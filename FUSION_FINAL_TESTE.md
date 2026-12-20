# Central Fusion 1.13.0 — layout aprovado

Versão de teste integral do visual aprovado por Tiago. Base: fusion-v5-audio (1.12.0). Esta versão não adiciona espelhamento de tela ou mapa via AirPlay.

## Interface
- Fundo preto e painéis grafite, tipografia DM Sans embutida no APK e utilizável offline (OFL); realce azul-turquesa.
- Player à esquerda: capa, título e artista reais, progresso quando reportado pela sessão do receptor; anterior, reproduzir/pausar e próxima. Toque no texto Spotify/AirPlay para abrir os ajustes; menu ⋮ no topo.
- Fusion prata à direita com animação discreta; mapa compacto abaixo do carro e atalho Buscar destino/Waze. A animação de ambiente percorre a linha superior em ambos os sentidos.
- O mapa usa GPS local e OpenStreetMap/osmdroid, sem desenho de ruas fictício. Wi-Fi Direct usa apenas os mapas já em cache; consulte a mensagem no painel. Waze pode precisar de internet. Não espelha o iPhone e não altera o iMirror.
- Mantém a identificação do app, as preferências, o acesso de mídia, o receptor escolhido, a proteção contra reprodução simultânea do player Android, o controle SYNC, a automação, a tela Ford e a gestão de estacionamento. As animações e o mapa pausam quando o dashboard está inativo ou em estacionamento.

## Teste no carro parado
1. Atualize a Central sem desinstalar iMirror/central anterior. Se Android reportar conflito de assinatura, não apague os dados: registre a mensagem.
2. Confirme reconhecimento do SYNC, Wi-Fi Direct e iMirror. Se necessário confirme em ⋮ > Spotify / AirPlay que está ativado (não mude o nome Pratik AirPlay). Automação do iPhone igual à anterior.
3. Toque uma música. Verifique capa, título, artista, tempo quando disponíveis e três controles da tela. Confira os comandos do volante e confirme que não toca música nativa em paralelo.
4. Confirme fundo preto, fontes, car layout e linha superior com movimento suave. Verifique mapa/cache, GPS e abertura de Waze via botão. Não dependa desse mapa para navegação até validar conexão e disponibilidade dos dados.
5. Desligue e ligue o carro três vezes: confirme suspensão/retorno, reconexão e retomada do Spotify pela automação do iPhone.

O build Android verifica compilação, não funcionamento físico. O comportamento e a legibilidade só serão confirmados no SM-T280.
