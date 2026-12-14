# REAPER Surface — Android APK

Projeto Android para conectar ao REAPER Surface Bridge no Windows pela rede local.

## Compilação automática
O workflow `.github/workflows/reaper-surface-apk.yml` compila o APK Debug no GitHub Actions ao receber push nesta branch. O artefato publicado chama-se `reaper-surface-debug-apk`.

## Requisitos
- Android 10 ou superior.
- REAPER Surface Bridge ativo no computador Windows, porta TCP 8080.
- Celular e computador na mesma rede Wi-Fi/LAN.
- Na tela do aplicativo, informe o endereço IP local do computador, por exemplo `http://192.168.15.2:8080`.

## Escopo atual
Esta é a primeira versão cliente baseada em WebView para abrir o painel servido pelo Bridge Windows. Ainda não implementa controles nativos completos de mixer, roteamento e parâmetros de plugins.
