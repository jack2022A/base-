# REAPER Surface Online - instalador corrigido para User pages
# Seleciona a pasta aberta pelo botão "User pages..." no REAPER.
$ErrorActionPreference = 'Stop'
$uri = 'https://raw.githubusercontent.com/jack2022A/base-/reaper-surface-apk/reaper-surface/web/reaper-surface-online.html'
$destName = 'REAPER_Surface_Online.html'
Add-Type -AssemblyName System.Windows.Forms

Write-Host 'REAPER Surface - instalacao da pagina personalizada' -ForegroundColor Cyan
Write-Host ''
Write-Host 'No REAPER, clique em Control/OSC/web > Web browser interface > User pages...'
Write-Host 'Na janela de selecao abaixo, escolha EXATAMENTE a pasta que foi aberta pelo REAPER.'
Write-Host ''

$dlg = New-Object System.Windows.Forms.FolderBrowserDialog
$dlg.Description = 'Selecione a pasta User pages aberta pelo botao do REAPER'
$dlg.ShowNewFolderButton = $false
if ($dlg.ShowDialog() -ne [System.Windows.Forms.DialogResult]::OK) {
  Write-Host 'Instalacao cancelada. Nenhum arquivo foi alterado.' -ForegroundColor Yellow
  exit 0
}
$folder = $dlg.SelectedPath
if (-not (Test-Path $folder -PathType Container)) { throw 'Pasta selecionada nao existe.' }

$temp = Join-Path $env:TEMP $destName
Invoke-WebRequest -Uri $uri -OutFile $temp -UseBasicParsing
if (-not (Test-Path $temp) -or (Get-Item $temp).Length -lt 3000) { throw 'Download incompleto; instalacao cancelada.' }

$target = Join-Path $folder $destName
if (Test-Path $target) {
  $backup = "$target.bak_$(Get-Date -Format yyyyMMdd_HHmmss)"
  Copy-Item $target $backup
  Write-Host "Backup criado: $backup" -ForegroundColor Yellow
}
Copy-Item $temp $target -Force

Write-Host ''
Write-Host 'PAGINA INSTALADA:' -ForegroundColor Green
Write-Host $target -ForegroundColor Green
Write-Host ''
Write-Host 'VOLTE AO REAPER:' -ForegroundColor Cyan
Write-Host '1. Feche a janela User pages e volte a Control Surface Settings.'
Write-Host '2. Abra Default interface e selecione REAPER_Surface_Online.html.'
Write-Host '3. Mantenha Run web server marcado e porta 8080.'
Write-Host '4. Clique Apply settings e depois OK.'
Write-Host '5. Use o Access URL mostrado pelo REAPER, acrescentando /REAPER_Surface_Online.html se necessario.'
Write-Host ''
Write-Host 'No Android, use o mesmo Wi-Fi do computador. Nao exponha a porta 8080 a internet.'
