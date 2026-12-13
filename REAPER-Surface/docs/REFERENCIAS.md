# Referências técnicas e avaliação

## REAmo — referência principal para REAPER
https://github.com/conormkelly/reamo
- Integração orientada ao REAPER, com extensão, frontend e protocolo WebSocket.
- Funcionalidades publicadas: mixer, FX, timeline, roteamento, controles e instrumentos.
- Licença indicada pelo projeto: MIT.
- Decisão: estudar arquitetura, protocolo e harness de testes; não copiar módulos sem revisar licença, autoria, dependências e compatibilidade.

## ReaLearn — referência de mapeamento
https://github.com/jonasdiemer/realearn
- Mapeamento MIDI/MCU/OSC com feedback.
- Decisão: usar como referência para modelo de bindings e feedback bidirecional, sem depender dele como camada de interface.

## Open Stage Control — referência de designer
https://github.com/gdg/open-stage-control
- Interface modular com editor visual e comunicação OSC/MIDI.
- Licença declarada: GPL-3.0.
- Decisão: estudar padrões de layout e interação. Não incorporar código GPL ao app sem decisão consciente sobre as obrigações de distribuição.

## Documentação oficial
- Android Studio: https://developer.android.com/studio
- Android build: https://developer.android.com/build
- ReaScript API: https://www.cockos.com/reaper/sdk/reascript/reascript.php

## Nota
Essas referências são projetos independentes. Não são dependências instaladas automaticamente nem garantem compatibilidade entre si.
