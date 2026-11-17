@echo off
setlocal
set "PRACTIKA_ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
if defined ANDROID_HOME set "PRACTIKA_ADB=%ANDROID_HOME%\platform-tools\adb.exe"
if not exist "%PRACTIKA_ADB%" exit /b 1
if "%~1"=="" (
  "%PRACTIKA_ADB%" reverse tcp:8080 tcp:8080
) else (
  "%PRACTIKA_ADB%" -s "%~1" reverse tcp:8080 tcp:8080
)
exit /b %errorlevel%

