; ==========================================================
; Instalador do Letícia Beauty Concept (Inno Setup 6.3 ou 7 - gratuito: https://jrsoftware.org/isdl.php)
;  Gera target\installer\LeticiaBeautyConcept-Setup-1.0.0.exe
;  Antes, gere a pasta do programa com scripts\jpackage.bat (ou use GERAR_INSTALADOR.bat, que faz tudo).
; ==========================================================

;  Pode compilar direto no Inno Setup (Build > Compile): se a pasta do programa ainda nao existir,
;  ele roda scripts\jpackage.bat sozinho antes de montar o instalador.
#define PastaApp AddBackslash(SourcePath) + "..\target\app\LeticiaBeautyConcept"
#if !FileExists(PastaApp + "\LeticiaBeautyConcept.exe")
  #pragma message "Pasta do programa nao encontrada: gerando com scripts\jpackage.bat (pode levar alguns minutos)..."
  #expr Exec(GetEnv("COMSPEC"), '/c "set SEM_EXPLORER=1&& "' + AddBackslash(SourcePath) + 'jpackage.bat""', AddBackslash(SourcePath) + "..", 1, 1)
#endif
#if !FileExists(PastaApp + "\LeticiaBeautyConcept.exe")
  #error A pasta target\app\LeticiaBeautyConcept nao foi gerada. Feche o Inno Setup, de dois cliques em GERAR_INSTALADOR.bat (na pasta do projeto) e leia a mensagem de erro que aparecer.
#endif

#define NomeApp "Letícia Beauty Concept"
#define Versao "1.0.0"
#define Exe "LeticiaBeautyConcept.exe"

[Setup]
AppId={{8C3E2A51-6F4B-4D2B-9B3E-1A7C5D2E9F10}
AppName={#NomeApp}
AppVersion={#Versao}
AppVerName={#NomeApp} {#Versao}
AppPublisher=UNIFAN - Engenharia de Software
DefaultDirName={localappdata}\Programs\LeticiaBeautyConcept
DefaultGroupName={#NomeApp}
DisableProgramGroupPage=yes
PrivilegesRequired=lowest
OutputDir=..\target\installer
OutputBaseFilename=LeticiaBeautyConcept-Setup-{#Versao}
SetupIconFile=..\src\main\resources\images\logo.ico
UninstallDisplayIcon={app}\{#Exe}
UninstallDisplayName={#NomeApp}
Compression=lzma2
SolidCompression=yes
WizardStyle=modern
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
CloseApplications=yes

[Languages]
Name: "pt"; MessagesFile: "compiler:Languages\BrazilianPortuguese.isl"

[Tasks]
Name: "atalho"; Description: "Criar atalho na área de trabalho"
Name: "backup"; Description: "Fazer backup automático dos dados todos os dias às 23:00"

[Files]
Source: "{#PastaApp}\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs
Source: "backup_agendado.bat"; DestDir: "{app}"; Flags: ignoreversion

[InstallDelete]
; atualização: remove a versão antiga do programa (os dados ficam em %USERPROFILE%\.bellagestao)
Type: filesandordirs; Name: "{app}\app"
Type: filesandordirs; Name: "{app}\runtime"

[Icons]
Name: "{autoprograms}\{#NomeApp}"; Filename: "{app}\{#Exe}"
Name: "{autodesktop}\{#NomeApp}"; Filename: "{app}\{#Exe}"; Tasks: atalho

[Run]
Filename: "schtasks.exe"; Parameters: "/Create /SC DAILY /TN LeticiaBeautyBackup /TR ""\""{app}\backup_agendado.bat\"""" /ST 23:00 /F"; Flags: runhidden; Tasks: backup
Filename: "{app}\{#Exe}"; Description: "Abrir o {#NomeApp} agora"; Flags: nowait postinstall skipifsilent

[UninstallRun]
Filename: "schtasks.exe"; Parameters: "/Delete /TN LeticiaBeautyBackup /F"; Flags: runhidden; RunOnceId: "RemoverBackup"
