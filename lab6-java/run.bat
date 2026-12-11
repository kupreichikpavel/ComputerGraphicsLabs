@echo off
cd /d "%~dp0"
java -jar Lab6.jar
if errorlevel 1 pause
