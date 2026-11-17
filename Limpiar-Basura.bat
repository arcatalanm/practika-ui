@echo off
setlocal EnableExtensions EnableDelayedExpansion
title Practika - Limpiar basura del proyecto
cd /d "%~dp0"

set "TARGETS=build app\build .gradle .kotlin .gradle-validation captures .externalNativeBuild .cxx .idea\caches"

echo ==============================================
echo  PRACTIKA - Limpieza de archivos generados
echo ==============================================
echo Carpeta: %CD%
echo.
echo Se eliminaran estas carpetas si existen:
for %%D in (%TARGETS%) do if exist "%%D\" echo   - %%D
for %%F in (*.hprof hs_err_pid*.log replay_pid*.log) do if exist "%%F" echo   - %%F
echo.
echo NO se toca: codigo fuente, docs, gradle wrapper, local.properties
echo ni la configuracion de .idea (solo su cache).
echo.

if /i "%~1"=="/y" goto run
choice /c SN /n /m "Continuar? [S/N]: "
if errorlevel 2 (
    echo.
    echo Cancelado.
    pause
    exit /b 0
)

:run
call :size_mb BEFORE

echo.
echo Deteniendo daemons de Gradle...
if exist "gradlew.bat" call gradlew.bat --stop >nul 2>&1

echo.
echo Eliminando archivos generados...
for %%D in (%TARGETS%) do call :remove_dir "%%D"
for %%F in (*.hprof hs_err_pid*.log replay_pid*.log) do (
    if exist "%%F" (
        echo   - %%F
        del /f /q "%%F" >nul 2>&1
    )
)

call :size_mb AFTER
set /a FREED=BEFORE-AFTER

echo.
echo ==============================================
echo  Limpieza terminada
echo ==============================================
echo  Tamanio antes:   %BEFORE% MB
echo  Tamanio despues: %AFTER% MB
echo  Liberado:        %FREED% MB
echo.
echo Nota: si Android Studio estaba abierto, puede volver a crear
echo .gradle y build al sincronizar. Eso es normal.
echo.
if /i not "%~1"=="/y" pause
exit /b 0

:remove_dir
if not exist "%~1\" exit /b 0
echo   - %~1
rd /s /q "%~1" >nul 2>&1
if exist "%~1\" (
    echo     [aviso] No se pudo eliminar por completo: %~1
) else (
    echo     OK
)
exit /b 0

:size_mb
set "%~1=0"
for /f "usebackq delims=" %%A in (`powershell -NoProfile -Command "$t=0; foreach($p in @('build','app\build','.gradle','.kotlin','.gradle-validation','captures','.externalNativeBuild','.cxx','.idea\caches')){ if(Test-Path $p){ foreach($f in (Get-ChildItem -LiteralPath $p -Recurse -File -Force -ErrorAction SilentlyContinue)){ $t += $f.Length } } }; [int]($t/1MB)"`) do set "%~1=%%A"
exit /b 0
