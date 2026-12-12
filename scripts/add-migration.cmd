@echo off
powershell.exe -NoProfile -File "%~dp0add-migration.ps1" %*
exit /b %errorlevel%
