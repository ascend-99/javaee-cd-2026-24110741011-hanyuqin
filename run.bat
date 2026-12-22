@echo off
chcp 65001 >nul
title 知衡 - JavaEE8 班级成绩管理
cd /d "%~dp0"

echo.
echo ============================================================
echo    知衡 - 班级学业质量管理系统（JavaEE8 / Tomcat9 / MySQL8）
echo ============================================================
echo.

where mvn >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Maven not found. Please install Maven and add it to PATH.
    pause
    exit /b 1
)

rem 优先使用用户目录下的 JDK11；没有则使用已有 JAVA_HOME
if exist "%USERPROFILE%\jdks\jdk-11\bin\java.exe" set "JAVA_HOME=%USERPROFILE%\jdks\jdk-11"
if exist "C:\Program Files\Java\jdk-11\bin\java.exe" set "JAVA_HOME=C:\Program Files\Java\jdk-11"

echo JAVA_HOME = %JAVA_HOME%
echo.
echo 请确认 MySQL80 服务已启动。
echo.

set "PORT_ARG="
if not "%~1"=="" set "PORT_ARG=-Dserver.port=%~1"

echo Starting with Maven (Java 11 / Tomcat9 / MySQL8)...
echo.
call mvn -Dfile.encoding=UTF-8 %PORT_ARG% compile exec:java

echo.
echo Server stopped. Press any key to close this window.
pause >nul
