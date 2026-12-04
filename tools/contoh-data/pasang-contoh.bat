@echo off
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0pasang-contoh.ps1"
if errorlevel 1 pause
