# REAPER Surface Online - instalador automatico
# Destino padrao do Web Remote: <REAPER resource path>\reaper_www_root
$ErrorActionPreference = 'Stop'
$uri = 'https://raw.githubusercontent.com/jack2022A/base-/reaper-surface-apk/reaper-surface/web/reaper-surface-online.html'
$resource = Join-Path $env:APPDATA 'REAPER'
$targetDir = Join-Path $resource 'reaper_www_root'
$fileName = 'reaper-surface-online.html'

Write-Host 'REAPER Surface Online - instalacao automatica' -ForegroundColor Cyan
if (-not (Test-Path $resource -PathType Container)) {
  throw "Pasta padrao do REAPER nao encontrada: $resource. No REAPER, use Options > Show REAPER resource path para confirmar a pasta de recursos."
}
New-Item -ItemType Directory -Force -Path $targetDir | Out-Null
$temp = Join-Path $env:TEMP $fileName
Invoke-WebRequest -Uri $uri -OutFile $temp -UseBasicParsing
if (-not (Test-Path $temp) -or (Get-Item $temp).Length -lt 3000) { throw 'Download incompleto; instalacao cancelada.' }
$target = Join-Path $targetDir $fileName
if (Test-Path $target) {
  $backup = "$target.bak_$(Get-Date -Format yyyyMMdd_HHmmss)"
  Copy-Item $target $backup
  Write-Host "Backup: $backup" -ForegroundColor Yellow
}
Copy-Item $temp $target -Force
Write-Host ''
Write-Host 'INSTALADO:' -ForegroundColor Green
Write-Host $target -ForegroundColor Green
Write-Host ''
Write-Host 'No REAPER:' -ForegroundColor Cyan
Write-Host '1. Preferences > Control/OSC/web > Web browser interface.'
Write-Host '2. Clique User pages... para abrir a pasta de paginas do Web Remote.'
Write-Host '3. Confirme que reaper-surface-online.html aparece nessa pasta.'
Write-Host '4. Feche a pasta; em Default interface escolha reaper-surface-online.html.'
Write-Host '5. Mantenha Run web server marcado, porta 8080; clique Apply settings.'
Write-Host '6. Acesse no celular pelo Access URL exibido pelo REAPER, seguido de /reaper-surface-online.html.'
Write-Host ''
Write-Host 'Se User pages abrir outra pasta, use Options > Show REAPER resource path para confirmar o caminho de recursos.'
Write-Host 'Nao exponha a porta 8080 a internet.'
