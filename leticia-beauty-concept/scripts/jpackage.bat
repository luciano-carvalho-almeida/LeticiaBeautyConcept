@echo off
REM ==========================================================
REM  Gera o executavel do Leticia Beauty Concept (Windows)
REM  Uso:
REM    scripts\jpackage.bat              -> pasta com LeticiaBeautyConcept.exe (nao precisa de nada extra)
REM    scripts\jpackage.bat instalador   -> instalador .exe (precisa do WiX Toolset 3.x instalado)
REM  Requer JDK 21 (com jpackage) e Maven no PATH.
REM ==========================================================
setlocal
cd /d "%~dp0.."

echo [1/3] Compilando e gerando o JAR...
call mvn -q clean package -DskipTests
if errorlevel 1 exit /b 1

set JAR=bellagestao-1.0.0-fat.jar
if not exist "target\%JAR%" (
    echo JAR fat nao encontrado. Verifique o maven-shade-plugin no pom.xml.
    exit /b 1
)

echo [2/3] Preparando arquivos...
if exist target\jpackage-input rmdir /s /q target\jpackage-input
mkdir target\jpackage-input
copy "target\%JAR%" target\jpackage-input\ >nul

echo [3/3] Gerando executavel...
if /i "%1"=="instalador" (
    jpackage --type exe ^
      --name "LeticiaBeautyConcept" --app-version 1.0.0 ^
      --input target\jpackage-input --main-jar %JAR% ^
      --main-class br.com.bellagestao.Launcher ^
      --icon src\main\resources\images\logo.ico ^
      --dest target\installer ^
      --win-shortcut --win-menu --win-dir-chooser ^
      --vendor "UNIFAN - Engenharia de Software" ^
      --description "Sistema de gestao para Leticia Beauty Concept" ^
      --java-options "-Dfile.encoding=UTF-8"
    if errorlevel 1 (
        echo.
        echo Falhou. O instalador .exe precisa do WiX Toolset 3.x: https://wixtoolset.org
        echo Sem WiX, rode apenas: scripts\jpackage.bat
        exit /b 1
    )
    echo Instalador gerado em target\installer\
) else (
    jpackage --type app-image ^
      --name "LeticiaBeautyConcept" --app-version 1.0.0 ^
      --input target\jpackage-input --main-jar %JAR% ^
      --main-class br.com.bellagestao.Launcher ^
      --icon src\main\resources\images\logo.ico ^
      --dest target\app ^
      --vendor "UNIFAN - Engenharia de Software" ^
      --java-options "-Dfile.encoding=UTF-8"
    if errorlevel 1 exit /b 1
    echo Programa gerado em target\app\LeticiaBeautyConcept\LeticiaBeautyConcept.exe
    echo Copie a pasta target\app\LeticiaBeautyConcept inteira para o computador da parceira.
)
endlocal
