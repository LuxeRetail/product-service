@echo off
powershell.exe -NoProfile -File "%~dp0migration-status.ps1" %*
exit /b %errorlevel%
