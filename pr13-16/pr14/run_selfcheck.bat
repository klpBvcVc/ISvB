@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
if not exist out mkdir out
javac -encoding UTF-8 -d out src\main\java\ru\edu\pr11\*.java
if errorlevel 1 exit /b 1
java -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -cp out ru.edu.pr11.SelfCheck %*
exit /b %errorlevel%
