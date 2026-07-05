@echo off
setlocal
cd /d "%~dp0"

where java >nul 2>nul
if errorlevel 1 (
    echo 未检测到 JDK，请先安装 JDK 17 或更高版本。
    echo 推荐安装: https://www.oracle.com/java/technologies/downloads/
    exit /b 1
)

if exist "%~dp0\gradlew.bat" (
    call "%~dp0\gradlew.bat" assembleDebug
) else (
    echo 未找到 gradlew.bat。请确认 Android 项目已完整初始化。
    exit /b 1
)
