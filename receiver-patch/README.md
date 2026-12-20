# Teste do receptor AirPlay em segundo plano (Android 5)
A Central Fusion 1.13.0 mostra capa real e controla o receptor quando existe uma MediaSession Android ativa. O iMirror original trata teclas na Activity e não fornece uma sessão de mídia em seu serviço. O port Android 5 v16 conserva a Activity e adapta o áudio à API 22.

Este patch experimental injeta apenas uma MediaSession no serviço existente, publicando metadados reais e encaminhando controles ao DACP do receptor. Não altera a recepção de áudio, o protocolo de rede nem o layout. Não envia áudio nem dados externos. Não inventa duração ou progresso.

## Fontes e licença
GPL-3.0, seguindo iMirror. Código correspondente:
- https://github.com/prat3ik/iMirror (upstream v1.0.0)
- https://github.com/inqstv/imirror-firetv-android5/tree/cc402502ecdb1d7cc6546148cf2081dc095ba2b5 (port Android 5 v16 e respectivas alterações)
- Este diretório contém o código Java e o script do patch adicional; a workflow `build-receiver-test.yml` é a receita de compilação.
O APK original não é versionado neste repositório. Esta é uma versão de teste não oficial; não há afiliação com iMirror ou Apple.

## Teste
O binário experimental usa o pacote original `dev.imirror.receiver` para que a Central instalada o reconheça. Como a assinatura é outra, Android pode exigir desinstalar o iMirror v16 anterior. Reserve o APK original e as configurações (nome do receptor e eventual PIN) antes de fazê-lo. Não desinstale a Central Fusion.
1. Carro parado, instale o novo receptor apenas depois de validar o build. Configure o mesmo nome do receptor que usa na automação do iPhone.
2. Confirme que o acesso à mídia da Central Fusion está habilitado e mantenha iMirror selecionado.
3. Reproduza música do iPhone via AirPlay e pressione Home. Verifique capa/título e se o volante, SYNC e botões da Central conseguem trocar e pausar faixas.
4. Se falhar, restaure o APK v16 original. Não faça atualizações automáticas do receptor até a validação.
O estado de pausa usa as referências do stream de áudio no receptor, não a flag que v16 mantém durante pause. Estado real, roteamento AVRCP, reconexão e desempenho só podem ser confirmados no tablet.
