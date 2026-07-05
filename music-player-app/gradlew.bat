@echo off
setlocal
set DIR=%~dp0
if exist "%DIR%gradleinat" (
  set GRADLE_EXE=%DIR%gradle\bin\gradle.bat
) else (
  set GRADLE_EXE=gradle.bat
)
"%GRADLE_EXE%" %*
