@echo off
title vanillaOS for Amazon Fire TV - Windows Installer
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\vanilla.ps1" menu
echo.
pause
