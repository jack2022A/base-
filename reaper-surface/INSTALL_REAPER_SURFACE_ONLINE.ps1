# REAPER Surface Online - instalador PowerShell
# Instala a página na pasta de páginas Web do REAPER. Não instala software de terceiros.
$ErrorActionPreference = 'Stop'
$Repo = 'https://raw.githubusercontent.com/jack2022A/base-/reaper-surface-apk/reaper-surface/web/reaper-surface-online.html'
$Resource = Join-Path $env:APPDATA 'REAPER'
$TargetDir = Join-Path $Resource 'reaper_www_root'
$Target = Join-Path $TargetDir 'reaper-surface-online.html'
Write-Host 'REAPER Surface Online - instalação' -ForegroundColor Cyan
if (-not (Test-Path $Resource)) {
  throw "Pasta de recursos do REAPER não encontrada em $Resource. Abra o REAPER e confirme Options > Show REAPER resource path."
}
New-Item -ItemType Directory -Force -Path $TargetDir | Out-Null
$Temp = Join-Path $env:TEMP 'reaper-surface-online.html'
Invoke-WebRequest -Uri $Repo -OutFile $Temp -UseBasicParsing
if ((Get-Item $Temp).Length -lt 3000) { throw 'Download incompleto; instalação cancelada.' }
Copy-Item $Temp $Target -Force
Write-Host ''
Write-Host 'Instalado em:' -ForegroundColor Green
Write-Host $Target
Write-Host ''
Write-Host 'Agora configure no REAPER:' -ForegroundColor Yellow
Write-Host '1. Options > Preferences > Control/OSC/web > Add.'
Write-Host '2. Selecione Web browser interface.'
Write-Host '3. Em Web interface, selecione reaper-surface-online.html.'
Write-Host '4. Marque Run web server, defina a porta 8080 e clique Apply.'
Write-Host '5. Permita o REAPER no Firewall do Windows para redes privadas.'
Write-Host '6. No celular, conectado ao mesmo Wi-Fi, abra http://IP-DO-PC:8080/reaper-surface-online.html'
Write-Host ''
Write-Host 'Para descobrir o IP do PC, execute: ipconfig'
Write-Host 'O REAPER deve permanecer aberto. Não exponha a porta 8080 à internet.'
