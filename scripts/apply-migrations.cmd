@echo off
powershell.exe -NoProfile -File "%~dp0apply-migrations.ps1" %*
exit /b %errorlevel%
