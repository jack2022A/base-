# REAPER Surface Online — instalador de interface personalizada
# Instala apenas a página customizada na pasta User pages do REAPER.
# Não substitui index.html nem altera a interface nativa original.
$ErrorActionPreference = 'Stop'
$RepoBase = 'https://raw.githubusercontent.com/jack2022A/base-/reaper-surface-apk/reaper-surface/web'
$PageName = 'REAPER_Surface_Online.html'
$Resource = Join-Path $env:APPDATA 'REAPER'
$UserPages = Join-Path $Resource 'reaper_www_root'
$Destination = Join-Path $UserPages $PageName
$Temp = Join-Path $env:TEMP $PageName

Write-Host ''
Write-Host '============================================' -ForegroundColor Cyan
Write-Host '   REAPER SURFACE — INSTALADOR PERSONALIZADO' -ForegroundColor Cyan
Write-Host '============================================' -ForegroundColor Cyan
Write-Host ''

if (-not (Test-Path $Resource)) {
  $portable = Read-Host 'Pasta padrão não encontrada. Informe a pasta de recursos do REAPER (Options > Show REAPER resource path)'
  if ([string]::IsNullOrWhiteSpace($portable) -or -not (Test-Path $portable)) {
    throw 'Pasta de recursos inválida. Nenhum arquivo foi alterado.'
  }
  $Resource = $portable
  $UserPages = Join-Path $Resource 'reaper_www_root'
  $Destination = Join-Path $UserPages $PageName
}
New-Item -ItemType Directory -Force -Path $UserPages | Out-Null

Write-Host '[1/4] Baixando a interface REAPER Surface...' -ForegroundColor Yellow
Invoke-WebRequest -Uri "$RepoBase/reaper-surface-online.html" -OutFile $Temp -UseBasicParsing
if ((Get-Item $Temp).Length -lt 3000) { throw 'Download incompleto. Instalação cancelada.' }

if (Test-Path $Destination) {
  $backup = "$Destination.bak-$(Get-Date -Format yyyyMMdd-HHmmss)"
  Copy-Item $Destination $backup
  Write-Host "Backup criado: $backup" -ForegroundColor DarkYellow
}
Copy-Item $Temp $Destination -Force

Write-Host '[2/4] Página personalizada instalada:' -ForegroundColor Green
Write-Host $Destination
Write-Host ''
Write-Host '[3/4] Configuração no REAPER:' -ForegroundColor Yellow
Write-Host '1. Abra REAPER > Options > Preferences > Control/OSC/web.'
Write-Host '2. Clique Add e selecione Web browser interface.'
Write-Host '3. Marque Run web server on port e use 8080 (ou outra porta livre).'
Write-Host '4. Em Default interface, selecione REAPER_Surface_Online.html.'
Write-Host '5. Clique Apply settings e depois OK.'
Write-Host '6. Anote o Access URL mostrado pelo REAPER.'
Write-Host ''
Write-Host '[4/4] Acesso pelo celular:' -ForegroundColor Yellow
Write-Host 'Conecte o Android à mesma rede Wi-Fi e abra:'
Write-Host 'http://IP-DO-PC:8080/REAPER_Surface_Online.html'
Write-Host ''
Write-Host 'IMPORTANTE: o REAPER precisa permanecer aberto.'
Write-Host 'No Firewall, permita o REAPER em rede Privada. Não exponha a porta à Internet.'
Write-Host ''
Write-Host 'Instalação concluída. A interface é uma página personalizada, não a tela nativa.'
