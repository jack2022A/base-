# REAPER Surface Online — desenvolvimento

## Objetivo
Interface web responsiva para controlar o REAPER a partir de Chrome/Android na rede local. Projeto independente; não utiliza código proprietário nem protocolo privado do MixSurface.

## O que existe nesta etapa
- Interface web em `web/index.html`.
- Bridge ReaScript Lua em `bridge/REAPER_Surface_Bridge_PRO.lua`.
- Transporte, faixas, volume, pan, mute, solo, arm e leitura de FX/parâmetros.
- Estrutura inicial de Master, medidores, sends/receives e navegação de presets.
- Servidor HTTP de desenvolvimento em `bridge/server_sem_token.js` (porta 8080).

## Decisão de arquitetura — importante
O REAPER tem um Web Browser Interface próprio e aceita páginas HTML/CSS/JavaScript na pasta User pages. Isso é útil para hospedar a interface sem um servidor web externo. Porém, o Web Remote nativo não deve ser confundido com uma API REST pública: o protocolo interno usado pelas páginas padrão precisa ser validado na versão instalada antes de migrar a ponte de comandos.

Por isso, esta etapa mantém o Bridge HTTP existente como caminho funcional de desenvolvimento. A migração para hospedagem no servidor nativo é uma etapa separada, condicionada a testes dos endpoints e do mecanismo de comandos do Web Remote. Não declarar a arquitetura nativa concluída antes desses testes.

## Próximas etapas
1. Validar o Bridge Lua no REAPER real (snapshot, comandos, medidores e parâmetros).
2. Corrigir e testar FX/presets em plugins Cockos, VST2 e VST3.
3. Implementar edição de sends/receives com confirmação e validação dos índices.
4. Implementar bancos de canais, busca, seleção e páginas personalizadas.
5. Testar a página em Android e desktop em rede local.
6. Avaliar a migração da hospedagem para User pages do Web Browser Interface.
7. Se a API do Web Remote não permitir o conjunto necessário, criar extensão nativa C++ usando o SDK oficial, em vez de fingir que uma página HTML isolada consegue controlar tudo.

## Segurança
O servidor de desenvolvimento atual não exige autenticação. Usar somente em rede local confiável; não expor a porta 8080 à internet. Antes de distribuição, implementar autenticação e validação de origem/comandos.

## Referências
- REAPER User Guide, seção “Controlling REAPER with a Web Browser Interface”: https://dlz.reaper.fm/userguide/ReaperUserGuide729d.pdf
- ReaScript API: https://www.reaper.fm/sdk/reascript/reascripthelp.html
- REAPER Extensions SDK: https://www.reaper.fm/sdk/plugin/plugin.php
- MixSurface setup (referência de arquitetura, não dependência): https://mixsurface.app/setup/
