@echo off
REM ==========================================================
REM  Duplo clique aqui para gerar o INSTALADOR do Leticia Beauty Concept.
REM  - Com o Inno Setup (6.3 ou 7) instalado (gratuito): gera LeticiaBeautyConcept-Setup-1.0.0.exe
REM  - Sem o Inno Setup: gera LeticiaBeautyConcept-Instalador.zip (instalar.bat dentro)
REM ==========================================================
setlocal
cd /d "%~dp0"
set "SEM_EXPLORER=1"
call scripts\jpackage.bat
if errorlevel 1 ( pause & exit /b 1 )

set "ISCC="
for /d %%D in ("%ProgramFiles%\Inno Setup*" "%ProgramFiles(x86)%\Inno Setup*" "%LOCALAPPDATA%\Programs\Inno Setup*") do (
    if exist "%%~D\ISCC.exe" set "ISCC=%%~D\ISCC.exe"
)
if not defined ISCC (
    where iscc >nul 2>nul && set "ISCC=iscc"
)
if not defined ISCC goto semInno

echo.
echo Gerando o instalador .exe com o Inno Setup: %ISCC%
"%ISCC%" /Q scripts\instalador.iss
if errorlevel 1 ( echo Falha no Inno Setup. & pause & exit /b 1 )
echo.
echo INSTALADOR PRONTO: target\installer\LeticiaBeautyConcept-Setup-1.0.0.exe
echo Envie esse unico arquivo para a parceira: ela da dois cliques e segue o assistente.
explorer "target\installer"
goto fim

:semInno
echo.
echo Inno Setup nao encontrado (baixe gratis em https://jrsoftware.org/isdl.php para gerar um Setup.exe).
echo Foi gerado o instalador em .zip: target\LeticiaBeautyConcept-Instalador.zip
echo A parceira extrai o .zip e da dois cliques em instalar.bat.
explorer "target"
:fim
pause
endlocal
