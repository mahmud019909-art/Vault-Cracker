@echo off
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle 9.6 was not found. Install Gradle 9.6 or generate a wrapper first.
  echo Then run: gradle wrapper --gradle-version 9.6
  pause
  exit /b 1
)
gradle build
if errorlevel 1 pause
