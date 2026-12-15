@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
for %%p in (pr3-4 pr5 pr6 pr7 pr8 pr9-12\pr9 pr9-12\pr10 pr9-12\pr11 pr9-12\pr12 pr13-16\pr13 pr13-16\pr14 pr13-16\pr15 pr13-16\pr16) do (
  echo ==== %%p ====
  call "%%p\run_selfcheck.bat"
  if errorlevel 1 exit /b 1
)
