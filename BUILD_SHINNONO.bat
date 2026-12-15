@echo off
set JAVA_HOME=%JAVA_HOME%
if not defined JAVA_HOME echo Please install JDK 21 and set JAVA_HOME.& pause & exit /b 1
gradlew.bat build
if errorlevel 1 pause
if not errorlevel 1 echo Built JAR is in build\libs\
pause
