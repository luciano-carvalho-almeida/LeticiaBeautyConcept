@echo off
REM Cria uma tarefa no Agendador do Windows: backup todos os dias as 23:00.
schtasks /Create /SC DAILY /TN "LeticiaBeautyBackup" /TR "\"%~dp0backup_agendado.bat\"" /ST 23:00 /F
echo.
echo Tarefa agendada criada: LeticiaBeautyBackup (diariamente as 23:00)
echo Para conferir: schtasks /Query /TN LeticiaBeautyBackup
pause
