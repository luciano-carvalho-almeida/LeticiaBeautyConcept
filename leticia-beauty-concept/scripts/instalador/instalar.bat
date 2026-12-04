@echo off
setlocal
title Instalar Leticia Beauty Concept
REM ==========================================================
REM  Instalador simples (nao precisa de administrador nem de programas extras).
REM  Copia o sistema para %LOCALAPPDATA%\Programs\LeticiaBeautyConcept,
REM  cria os atalhos e agenda o backup diario. Os dados NAO sao apagados
REM  ao reinstalar/atualizar (ficam em %USERPROFILE%\.bellagestao).
REM ==========================================================
set "ORIGEM=%~dp0LeticiaBeautyConcept"
set "DESTINO=%LOCALAPPDATA%\Programs\LeticiaBeautyConcept"

if not exist "%ORIGEM%\LeticiaBeautyConcept.exe" (
    echo Nao encontrei a pasta LeticiaBeautyConcept ao lado deste arquivo.
    echo Extraia o .zip inteiro ^(botao direito ^> Extrair tudo^) e rode o instalar.bat de dentro da pasta extraida.
    pause
    exit /b 1
)
tasklist /FI "IMAGENAME eq LeticiaBeautyConcept.exe" | find /I "LeticiaBeautyConcept.exe" >nul
if not errorlevel 1 (
    echo O sistema esta aberto. Feche-o e rode o instalador de novo.
    pause
    exit /b 1
)

echo Instalando em %DESTINO% ...
if exist "%DESTINO%\app" rmdir /s /q "%DESTINO%\app"
if exist "%DESTINO%\runtime" rmdir /s /q "%DESTINO%\runtime"
robocopy "%ORIGEM%" "%DESTINO%" /E /NFL /NDL /NJH /NJS /NP >nul
if %errorlevel% GEQ 8 (
    echo Erro ao copiar os arquivos.
    pause
    exit /b 1
)
copy /y "%~dp0backup_agendado.bat" "%DESTINO%\" >nul
copy /y "%~dp0desinstalar.bat" "%DESTINO%\" >nul

echo Criando atalhos na area de trabalho e no menu Iniciar...
powershell -NoProfile -ExecutionPolicy Bypass -Command "$s = New-Object -ComObject WScript.Shell; foreach ($p in @([Environment]::GetFolderPath('Desktop'), [Environment]::GetFolderPath('Programs'))) { $l = $s.CreateShortcut((Join-Path $p 'Leticia Beauty Concept.lnk')); $l.TargetPath = $env:DESTINO + '\LeticiaBeautyConcept.exe'; $l.WorkingDirectory = $env:DESTINO; $l.IconLocation = $env:DESTINO + '\LeticiaBeautyConcept.exe,0'; $l.Description = 'Sistema de gestao Leticia Beauty Concept'; $l.Save() }; $u = $s.CreateShortcut((Join-Path ([Environment]::GetFolderPath('Programs')) 'Desinstalar Leticia Beauty Concept.lnk')); $u.TargetPath = $env:DESTINO + '\desinstalar.bat'; $u.WorkingDirectory = $env:TEMP; $u.Save()"

echo Agendando backup automatico (todos os dias as 23:00)...
schtasks /Create /SC DAILY /TN "LeticiaBeautyBackup" /TR "\"%DESTINO%\backup_agendado.bat\"" /ST 23:00 /F >nul 2>nul

echo.
echo ==========================================================
echo  Instalacao concluida!
echo  Abra pelo atalho "Leticia Beauty Concept" na area de trabalho.
echo  Para remover: menu Iniciar ^> Desinstalar Leticia Beauty Concept
echo ==========================================================
echo.
choice /C SN /M "Abrir o sistema agora"
if errorlevel 2 goto fim
start "" "%DESTINO%\LeticiaBeautyConcept.exe"
:fim
endlocal
