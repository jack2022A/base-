# Contrato inicial do Bridge

Base URL configurável pelo usuário, por exemplo `http://192.168.1.20:8765`.

Todas as chamadas `/api/*` incluem o cabeçalho `X-Surface-Token`.

## GET /api/status
Resposta esperada:
```json
{
  "connected": true,
  "updated": "12:30:00",
  "playState": "Stopped",
  "tracks": [
    {
      "name": "Vocal",
      "volume": 1.0,
      "mute": false,
      "solo": false,
      "fx": [
        { "name": "Waves CLA-76", "params": 30 }
      ]
    }
  ]
}
```

## POST /api/command
Comandos permitidos no MVP:
- `{"type":"play"}`
- `{"type":"pause"}`
- `{"type":"stop"}`
- `{"type":"refresh"}`
- `{"type":"track_volume","track":0,"value":0.85}`
- `{"type":"track_mute","track":0}`
- `{"type":"track_solo","track":0}`

A indexação de faixa começa em zero. Volume é linear (0.0–2.0) neste MVP.

## Próximas extensões
- `fx_param`: controle normalizado de parâmetros FX.
- Seleção de FX e leitura detalhada de parâmetros.
- Eventos push via WebSocket para sincronização de baixa latência.

Este documento define um contrato de desenvolvimento; a implementação do Bridge deve ser testada contra o REAPER real antes de declarar compatibilidade.
