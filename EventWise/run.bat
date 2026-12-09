@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -d out src\*.java src\model\*.java src\exception\*.java src\service\*.java src\storage\*.java src\gui\*.java
if errorlevel 1 pause & exit /b 1
java -cp out Main
