@echo off
setlocal
title Desinstalar Leticia Beauty Concept
set "DESTINO=%LOCALAPPDATA%\Programs\LeticiaBeautyConcept"
echo Isto remove o programa, os atalhos e o backup agendado.
echo Os DADOS e os BACKUPS ficam guardados em %USERPROFILE%\.bellagestao
choice /C SN /M "Desinstalar"
if errorlevel 2 exit /b 0
schtasks /Delete /TN "LeticiaBeautyBackup" /F >nul 2>nul
powershell -NoProfile -ExecutionPolicy Bypass -Command "foreach ($p in @([Environment]::GetFolderPath('Desktop'), [Environment]::GetFolderPath('Programs'))) { Remove-Item -LiteralPath (Join-Path $p 'Leticia Beauty Concept.lnk') -ErrorAction SilentlyContinue }; Remove-Item -LiteralPath (Join-Path ([Environment]::GetFolderPath('Programs')) 'Desinstalar Leticia Beauty Concept.lnk') -ErrorAction SilentlyContinue"
cd /d "%TEMP%"
echo Programa removido.
start "" /min cmd /c "timeout /t 2 >nul & rmdir /s /q "%DESTINO%""
endlocal
