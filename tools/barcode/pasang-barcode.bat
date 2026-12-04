@echo off
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scene.ps1" %*
if errorlevel 1 pause
