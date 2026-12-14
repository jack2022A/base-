# REAPER Surface — arquitetura de espelhamento Android

## Objetivo
O Android 10+ funciona como uma superfície de controle/monitoramento do REAPER que está executando no Windows. O Windows continua sendo o host de áudio: os projetos, plugins, licenças, processamento DSP e interfaces originais permanecem no computador. O Android descobre o estado da sessão e apresenta controles correspondentes.

## O que significa “espelhar”
Quando uma faixa, FX ou parâmetro é adicionado/removido no REAPER, o Bridge atualiza o inventário e o Android reconstrói a tela:
- Faixas, pastas, buses, returns e master.
- Ordem e estado dos FX em cada cadeia.
- Nome do plugin, fabricante, formato e estado bypass/offline quando disponível.
- Parâmetros que o host expõe para automação/controle, valor normalizado e valor formatado.
- Sends/receives, volume, pan, mute, solo, arm, monitoramento e estado do transporte.
- Seleção de faixa/FX e parâmetros favoritos/macros.

O espelhamento é de metadados e controles do host. Não é uma cópia binária do plugin nem uma transmissão automática da janela gráfica Windows.

## Limite importante: interface gráfica original dos plugins
Waves V14 e FabFilter VST3/VST2 são executados no REAPER para Windows. Seus binários e GUIs Windows não são executáveis Android. Portanto:
1. O Android não carrega nem processa os plugins Waves/FabFilter.
2. A janela original do plugin continua no Windows.
3. O app Android cria uma janela remota própria, com controles para os parâmetros publicados pelo REAPER.
4. Um modo opcional de espelhamento remoto de tela poderia transmitir vídeo da janela Windows, mas seria apenas visual; toque não vira controle automaticamente e latência/rede/escala precisam ser tratados. A primeira versão deve priorizar controles nativos Android, não streaming da GUI.

## Integração REAPER
Usar uma extensão ReaScript Lua executada dentro do REAPER para consultar e alterar estado pela API oficial:
- Enumeração: `CountTracks`, `GetTrack`, `TrackFX_GetCount`, `TrackFX_GetFXName`, `TrackFX_GetNumParams`, `TrackFX_GetParamName`.
- Leitura: `GetTrackName`, `GetMediaTrackInfo_Value`, `TrackFX_GetParamNormalized`, `TrackFX_GetFormattedParamValue`, estado do transporte e seleção.
- Escrita: `SetMediaTrackInfo_Value`, `TrackFX_SetParamNormalized`, comandos de ação validados.
- Atualizar o snapshot quando houver mudança de projeto, faixa, FX ou parâmetro, e também por polling leve como fallback.
- Toda chamada da API REAPER deve ocorrer no contexto seguro do ReaScript/REAPER; o servidor Node não chama a API diretamente.

## Bridge Windows
Serviço local com:
- HTTP para handshake, configuração e snapshot inicial.
- WebSocket para eventos incrementais e controle bidirecional de baixa latência.
- Autenticação por token gerado localmente, vinculação à LAN privada, firewall restrito à rede privada e sem exposição à internet.
- IPC entre Node e ReaScript (fila de comandos + snapshot versionado). Comandos têm ID, prazo, confirmação e erro explícito.
- Descoberta automática via QR Code contendo IP/porta/token temporário ou pareamento com código; nunca colocar token permanente em QR público.

## Contrato de dados proposto
### Snapshot
```json
{
  "schema": 1,
  "session": {"project": "Projeto.rpp", "tempo": 120, "playing": false},
  "tracks": [{
    "id": "track-guid",
    "index": 0,
    "name": "Vocal Lead",
    "volumeDb": 0.0,
    "pan": 0.0,
    "mute": false,
    "solo": false,
    "armed": false,
    "fx": [{
      "id": "track-guid:fx:0",
      "index": 0,
      "name": "FabFilter Pro-Q",
      "vendor": "FabFilter",
      "format": "VST3",
      "enabled": true,
      "parameters": [{
        "index": 0,
        "name": "Band 1 Frequency",
        "normalized": 0.5,
        "display": "1.00 kHz",
        "automatable": true
      }]
    }]
  }]
}
```

IDs estáveis devem usar GUID de faixa + identificador/posição FX; índices podem mudar quando o usuário reorganiza faixas ou plugins. O cliente deve reconciliar o snapshot e não presumir que o índice anterior continua válido.

### Comandos
- `transport.play|pause|stop|record`
- `track.setVolume|setPan|setMute|setSolo|setArm`
- `fx.setEnabled`
- `fx.setParameter` com faixa GUID, FX identificador, índice/ID de parâmetro e valor normalizado 0..1
- `fx.select`, `track.select`
- `send.setVolume|setPan|setMute`
- `project.getSnapshot`, `project.refresh`

Comandos de escrita retornam confirmação com valor efetivamente lido de volta do REAPER. A UI mostra desconexão/erro e não simula sucesso.

## Interface Android — telas
1. **Sessão:** nome do projeto, BPM, transporte, estado de conexão e medidores.
2. **Mixer:** canais em faixas deslizáveis, faders, pan, mute/solo/arm, bancos, master.
3. **FX por faixa:** lista dinâmica na mesma ordem do REAPER, bypass, abrir painel de parâmetros.
4. **Editor de plugin remoto:** parâmetros em grupos, busca, favoritos, valor numérico, knob/fader, reset e macros. Nome real e valor formatado vêm do host.
5. **Waves:** filtro de fabricante Waves e agrupamento de plugins detectados; não inventar catálogo instalado.
6. **FabFilter:** filtro FabFilter; painel genérico baseado nos parâmetros expostos pelo REAPER. Controles especiais (ex.: gráfico de EQ Pro-Q) só após mapeamento específico validado; o painel genérico continua como fallback.
7. **Racks:** templates de cadeias favoritos e macros; o rack só é aplicado quando o usuário confirma, sem sobrescrever cadeias existentes.
8. **Routing:** sends, receives, buses e saídas.
9. **Automação:** selecionar parâmetro, armar envelope e acompanhar estado; edição avançada por etapas.
10. **Cenas:** snapshots de layout/foco/seleção e, opcionalmente, valores de parâmetros com confirmação explícita.
11. **Ajustes:** pareamento, endereço, token, latência, orientação tablet/celular e reconexão.

## Waves V14 e FabFilter
- Detectar o que o REAPER realmente enumerar na máquina; não presumir que todo o catálogo está instalado ou licenciado.
- Preferir VST3 em novas sessões. Waves informa V14 64-bit e recomenda VST3 para novas sessões; VST2 legado pode continuar em projetos existentes conforme a instalação.
- O app não distribui, copia, instala, desbloqueia nem contorna licenças Waves/FabFilter. Ele controla instâncias legítimas já carregadas no REAPER.
- Waves V14 deve ser reconhecido pelo nome/vendor/formato informado pelo host. StudioRack pode hospedar plugins VST3 compatíveis, mas isso não transforma o rack em plugin Android.
- FabFilter também é controlado através dos parâmetros que o host expõe. A GUI nativa continua no Windows.

## Segurança e confiabilidade
- Nunca escutar em 0.0.0.0 sem firewall e autenticação explícitos; padrão LAN privada.
- Token aleatório por instalação, armazenamento seguro no Android e rotação.
- Sem comando arbitrário de shell, sem execução de script vindo do tablet e sem acesso à pasta de projetos por padrão.
- Undo/redo do REAPER deve ser respeitado; alterações em parâmetros podem criar pontos de undo conforme a operação.
- Modo somente leitura para monitoramento.
- Mostrar claramente se a conexão está online, atrasada ou desconectada.

## Fases de implementação
### Fase 1 — integração real mínima
Bridge + ReaScript: snapshot de sessão/faixas, transporte, volume/pan/mute/solo, inventário FX e leitura/escrita de parâmetros. Android consome o estado real. Testar com projeto cópia.
### Fase 2 — espelhamento completo
Detecção de alterações em tempo real, sends/receives, seleção de FX, busca, favoritos e painel de parâmetros.
### Fase 3 — experiência Waves/FabFilter
Perfis de layout para plugins mais usados, macros e parâmetros agrupados; testar cada versão instalada e cada parâmetro.
### Fase 4 — cenas, automação e monitoramento
Snapshots, envelopes, medidores e monitoramento de áudio se tecnicamente viável na rede local.
### Fase 5 — acabamento e distribuição
Testes Android 10 em diante, assinatura APK v2/v3, testes de rede, reconexão e instalador Bridge Windows.

## Critérios de aceite
- Ao adicionar/remover/mover faixa ou FX no REAPER, o Android atualiza sem reiniciar o app.
- O nome/ordem do FX no app corresponde ao projeto aberto.
- Alterar parâmetro no Android altera a instância correta no REAPER e a leitura de retorno confirma o valor.
- Alterar parâmetro no plugin no Windows atualiza o app.
- Desconectar Wi-Fi não perde o projeto nem deixa controles falsamente ativos.
- Projeto de teste é cópia; nenhum teste é feito sobre o único arquivo original.
