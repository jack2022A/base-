# Bridge Windows — módulo planejado

O Bridge é o serviço local que fará a ponte entre o APK e o REAPER.

## Responsabilidades
- Servir a API local autenticada ao tablet.
- Encaminhar comandos para um ReaScript/integração executada no REAPER.
- Ler snapshot de faixas, estado do transporte e inventário FX.
- Evoluir para parâmetros FX bidirecionais e medidores.

## Estado
A pasta documenta o contrato pretendido. O serviço Node.js e o ReaScript do pacote de teste anterior ainda precisam ser incorporados e validados neste repositório. Não considerar o Bridge integrado apenas pela presença desta documentação.

## Segurança
A versão de desenvolvimento deve escutar somente em rede privada, exigir token e não oferecer port-forwarding/exposição pública. Antes de distribuição, migrar para autenticação robusta e transporte TLS.
