@echo off
setlocal
set "PRACTIKA_ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
if defined ANDROID_SDK_ROOT set "PRACTIKA_ADB=%ANDROID_SDK_ROOT%\platform-tools\adb.exe"
if defined ANDROID_HOME set "PRACTIKA_ADB=%ANDROID_HOME%\platform-tools\adb.exe"
if not exist "%PRACTIKA_ADB%" (
  echo No se encontro adb. Configura ANDROID_HOME con la carpeta del SDK de Android.
  exit /b 1
)

set "PRACTIKA_FOUND=0"
set "PRACTIKA_FAILED=0"
if not "%~1"=="" goto selected

for /f "skip=1 tokens=1,2" %%A in ('"%PRACTIKA_ADB%" devices') do (
  if "%%B"=="device" call :connect "%%A"
  if "%%B"=="unauthorized" echo %%A: acepta la depuracion USB en el celular y vuelve a ejecutar este script.
  if "%%B"=="offline" echo %%A: dispositivo desconectado. Reconectalo y vuelve a ejecutar este script.
)
if "%PRACTIKA_FOUND%"=="0" (
  echo No hay dispositivos disponibles. Conecta el celular con depuracion USB o inicia el emulador.
  exit /b 1
)
exit /b %PRACTIKA_FAILED%

:selected
call :connect "%~1"
exit /b %PRACTIKA_FAILED%

:connect
set "PRACTIKA_FOUND=1"
"%PRACTIKA_ADB%" -s "%~1" reverse tcp:8080 tcp:8080
if errorlevel 1 (
  echo No se pudo conectar el backend con %~1.
  set "PRACTIKA_FAILED=1"
) else (
  echo %~1: http://127.0.0.1:8080/ conectado al puerto 8080 del computador.
)
exit /b 0

