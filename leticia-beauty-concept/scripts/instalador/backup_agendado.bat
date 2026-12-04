@echo off
REM Backup automatico do banco H2 (copia o arquivo .mv.db para um .zip).
REM Recomendado com o sistema FECHADO (por isso o horario das 23:00).
REM Com o sistema aberto, prefira o botao "Fazer backup" do menu.
set PASTA_DADOS=%USERPROFILE%\.bellagestao\dados
set PASTA_BKP=%USERPROFILE%\.bellagestao\backups
if not exist "%PASTA_BKP%" mkdir "%PASTA_BKP%"
powershell -NoProfile -Command "$d = Get-Date -Format 'yyyy-MM-dd-HHmmss'; Compress-Archive -Path '%PASTA_DADOS%\bellagestao.mv.db' -DestinationPath ('%PASTA_BKP%\bellagestao-' + $d + '.zip') -Force"
REM Mantem apenas os 30 backups mais recentes
powershell -NoProfile -Command "Get-ChildItem '%PASTA_BKP%\bellagestao-*.zip' | Sort-Object LastWriteTime -Descending | Select-Object -Skip 30 | Remove-Item -Force"
