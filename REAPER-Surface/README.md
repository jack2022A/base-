# REAPER Surface

Aplicativo Android + Bridge Windows para controlar o REAPER 7 a partir de tablet Android 10+.

## Objetivo
Criar uma superfície de controle própria, inspirada nos fluxos de trabalho do MixSurface e Mixing Station, com integração direta ao REAPER e suporte a inventário/controle de parâmetros de plugins, incluindo Waves VST3.

## Arquitetura
- `android/`: aplicativo Android nativo (primeiro MVP em Java; avaliar Flutter para evolução multiplataforma).
- `bridge/`: serviço local Windows e camada ReaScript.
- `docs/`: decisões, protocolos e referências técnicas.
- `app/`: módulo Android Gradle.

O tablet não acessa o processo do REAPER diretamente. O Bridge comunica com o REAPER através de ReaScript/API e expõe uma interface autenticada na rede local.

## Referências técnicas pesquisadas
1. **REAmo** — https://github.com/conormkelly/reamo  
   Referência principal para integração REAPER: extensão, frontend web, WebSocket, FX, mixer e testes com REAPER real. A página do projeto declara licença MIT. Avaliar código e dependências antes de reutilizar qualquer trecho.
2. **ReaLearn** — https://github.com/jonasdiemer/realearn  
   Referência para mapeamento MIDI/MCU/OSC com feedback bidirecional. Não é o motor de interface do nosso aplicativo.
3. **Open Stage Control** — https://github.com/gdg/open-stage-control  
   Referência de editor modular de controles OSC/MIDI. O projeto declara GPL-3.0; usar como referência de comportamento e respeitar a licença se houver derivação de código.

## Regras do projeto
- Android mínimo: API 29 (Android 10).
- Nunca alterar projetos REAPER do usuário durante testes iniciais.
- Bridge deve escutar apenas na rede privada/local, com autenticação; nunca expor a porta diretamente à internet.
- Separar comandos de transporte, mixer, parâmetros FX e edição de layouts.
- Fazer testes com projeto REAPER descartável antes de uso em sessões reais.
- Não incluir bibliotecas, plugins ou recursos proprietários Waves/Apple no repositório.

## Etapas
1. APK de conexão: conexão, estado do REAPER, transporte, leitura de faixas.
2. Mixer e FX: volume, pan, mute/solo, inventário e parâmetros.
3. Designer: racks, bancos, layouts, medidores e presets.

## Estado atual
Bootstrap inicial versionado. Ainda não é uma versão pronta para distribuição. A compilação e os testes com REAPER real são critérios obrigatórios antes de marcar uma versão como funcional.
