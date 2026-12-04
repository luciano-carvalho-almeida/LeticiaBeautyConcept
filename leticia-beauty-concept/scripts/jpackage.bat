@echo off
REM ==========================================================
REM  Gera o executavel do Leticia Beauty Concept (Windows)
REM  Uso:
REM    scripts\jpackage.bat              -> pasta com LeticiaBeautyConcept.exe + LeticiaBeautyConcept-Instalador.zip
REM    scripts\jpackage.bat instalador   -> instalador .exe pelo jpackage (precisa do WiX Toolset 3.x)
REM  Para um Setup.exe sem WiX, use GERAR_INSTALADOR.bat (Inno Setup).
REM  Precisa de JDK 21 e Maven. Se nao estiverem no PATH, o script procura
REM  o JDK baixado pelo IntelliJ (%USERPROFILE%\.jdks) e o Maven que vem com o IntelliJ.
REM ==========================================================
setlocal EnableDelayedExpansion
cd /d "%~dp0.."

REM ---------- 1. Localiza o JDK 21 (com jpackage) ----------
set "JPACKAGE="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\jpackage.exe" set "JPACKAGE=%JAVA_HOME%\bin\jpackage.exe"
if not defined JPACKAGE (
    for /d %%D in ("%USERPROFILE%\.jdks\*21*" "%ProgramFiles%\Java\jdk-21*" "%ProgramFiles%\Eclipse Adoptium\jdk-21*" "%ProgramFiles%\Microsoft\jdk-21*") do (
        if exist "%%~D\bin\jpackage.exe" (
            set "JAVA_HOME=%%~D"
            set "JPACKAGE=%%~D\bin\jpackage.exe"
        )
    )
)
if not defined JPACKAGE (
    where jpackage >nul 2>nul && set "JPACKAGE=jpackage"
)
if not defined JPACKAGE (
    echo ERRO: JDK 21 nao encontrado.
    echo No IntelliJ: File ^> Project Structure ^> SDK ^> Download JDK ^(versao 21^).
    echo Ou defina JAVA_HOME apontando para a pasta do JDK 21.
    pause
    exit /b 1
)
echo JDK: %JAVA_HOME%

REM ---------- 2. Localiza o Maven ----------
set "MVN="
where mvn >nul 2>nul && set "MVN=mvn"
if not defined MVN (
    for /d %%D in ("%ProgramFiles%\JetBrains\IntelliJ IDEA*" "%LOCALAPPDATA%\Programs\IntelliJ IDEA*" "%LOCALAPPDATA%\JetBrains\Toolbox\apps\IDEA-U\ch-0\*" "%LOCALAPPDATA%\JetBrains\Toolbox\apps\IDEA-C\ch-0\*" "%LOCALAPPDATA%\JetBrains\Toolbox\apps\intellij-idea-ultimate\*" "%LOCALAPPDATA%\JetBrains\Toolbox\apps\intellij-idea-community-edition\*") do (
        if exist "%%~D\plugins\maven\lib\maven3\bin\mvn.cmd" set "MVN=%%~D\plugins\maven\lib\maven3\bin\mvn.cmd"
    )
)
if not defined MVN (
    echo ERRO: Maven nao encontrado ^(nem no PATH nem dentro do IntelliJ^).
    echo Alternativa: no IntelliJ, painel Maven ^> Lifecycle ^> package, e rode este script de novo.
    if not exist "target\bellagestao-1.0.0-fat.jar" ( pause & exit /b 1 )
    echo Usando o JAR ja existente em target\.
) else (
    echo Maven: !MVN!
    echo [1/3] Compilando e gerando o JAR...
    call "!MVN!" -q clean package -Dmaven.test.skip=true
    if errorlevel 1 ( pause & exit /b 1 )
)

set JAR=bellagestao-1.0.0-fat.jar
if not exist "target\%JAR%" (
    echo JAR fat nao encontrado. Verifique o maven-shade-plugin no pom.xml.
    pause
    exit /b 1
)

echo [2/3] Preparando arquivos...
if exist target\jpackage-input rmdir /s /q target\jpackage-input
mkdir target\jpackage-input
copy "target\%JAR%" target\jpackage-input\ >nul

echo [3/3] Gerando executavel...
if /i "%1"=="instalador" (
    if exist target\installer rmdir /s /q target\installer
    "%JPACKAGE%" --type exe ^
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
        pause
        exit /b 1
    )
    echo.
    echo Instalador gerado em target\installer\LeticiaBeautyConcept-1.0.0.exe
) else (
    if exist target\app rmdir /s /q target\app
    "%JPACKAGE%" --type app-image ^
      --name "LeticiaBeautyConcept" --app-version 1.0.0 ^
      --input target\jpackage-input --main-jar %JAR% ^
      --main-class br.com.bellagestao.Launcher ^
      --icon src\main\resources\images\logo.ico ^
      --dest target\app ^
      --vendor "UNIFAN - Engenharia de Software" ^
      --java-options "-Dfile.encoding=UTF-8"
    if errorlevel 1 ( pause & exit /b 1 )
    echo.
    echo Programa gerado em target\app\LeticiaBeautyConcept\LeticiaBeautyConcept.exe
    call :zipInstalador
    if not defined SEM_EXPLORER explorer "target"
)
endlocal
exit /b 0

REM ---------- instalador em .zip (pasta do programa + instalar.bat), sem programas extras ----------
:zipInstalador
echo Montando target\LeticiaBeautyConcept-Instalador.zip ...
if exist target\instalador-zip rmdir /s /q target\instalador-zip
mkdir target\instalador-zip
xcopy /e /i /q /y "target\app\LeticiaBeautyConcept" "target\instalador-zip\LeticiaBeautyConcept" >nul
copy /y scripts\instalador\*.* target\instalador-zip\ >nul
if exist target\LeticiaBeautyConcept-Instalador.zip del target\LeticiaBeautyConcept-Instalador.zip
powershell -NoProfile -Command "Compress-Archive -Path 'target\instalador-zip\*' -DestinationPath 'target\LeticiaBeautyConcept-Instalador.zip'"
echo Instalador .zip: target\LeticiaBeautyConcept-Instalador.zip
exit /b 0
