# REAPER Surface

Projeto de superfície de controle para **REAPER 7**, com aplicativo Android (Android 10+) e um Bridge local para comunicação com o REAPER.

> **Estado do projeto:** desenvolvimento inicial. O app Android tem uma estrutura de interface e uma configuração de compilação. O Bridge e a integração com uma instância real do REAPER ainda precisam ser implementados e validados. Não é uma versão pronta para produção.

## Onde está o projeto
- Aplicativo e documentação: [REAPER-Surface/](REAPER-Surface/)
- Arquitetura e referências: [docs/REFERENCIAS.md](REAPER-Surface/docs/REFERENCIAS.md)
- Contrato inicial da API: [docs/PROTOCOL.md](REAPER-Surface/docs/PROTOCOL.md)
- Workflow de compilação: [.github/workflows/reaper-surface-android.yml](.github/workflows/reaper-surface-android.yml)

## Plano de desenvolvimento
1. **Etapa 1 — conexão:** APK instalável, Bridge Windows, teste de conectividade, estado do REAPER e transporte.
2. **Etapa 2 — mixer/FX:** faixas, faders, mute/solo, inventário de plugins e parâmetros.
3. **Etapa 3 — designer:** bancos, layouts, racks e personalização de superfícies.

## Compilar APK
O GitHub Actions compila um APK de depuração quando há alterações relevantes no diretório `REAPER-Surface`, em pull requests ou por execução manual. O arquivo fica em **Actions → execução do workflow → Artifacts**.

Também é possível compilar localmente com JDK 17, Android SDK Platform 35 e Gradle 8.9:
```powershell
cd REAPER-Surface
gradle --no-daemon assembleDebug
```
Saída: `app/build/outputs/apk/debug/app-debug.apk`.

## Segurança e privacidade
- Não publique tokens, senhas, certificados ou arquivos de sessão.
- O Bridge deverá aceitar conexões apenas na rede privada/local por padrão.
- Não exponha a porta do Bridge diretamente à internet.
- O token do MVP é uma proteção básica de desenvolvimento, não substitui TLS e autenticação robusta.

## Licença
O código original deste repositório está sob MIT. Dependências externas mantêm suas próprias licenças; consulte os avisos antes de distribuir binários.
