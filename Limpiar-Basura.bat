@echo off
setlocal EnableExtensions EnableDelayedExpansion
title Practika - Limpiar basura del proyecto
cd /d "%~dp0" || exit /b 1

set "TARGETS=build app\build app\debug app\release .gradle .kotlin .gradle-validation captures .externalNativeBuild .cxx .idea\caches"
set "FILES=*.apk *.apk.idsig app\*.apk app\*.apk.idsig *.hprof hs_err_pid*.log replay_pid*.log"

echo ==============================================
echo  PRACTIKA - Limpieza de archivos generados
echo ==============================================
echo Carpeta: %CD%
echo.
echo Se eliminaran estas carpetas si existen:
for %%D in (%TARGETS%) do if exist "%%D\" echo   - %%D
echo Y estos archivos generados, incluidas las APK exportadas:
for %%F in (%FILES%) do if exist "%%F" echo   - %%F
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
for %%F in (%FILES%) do (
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
set "PRACTIKA_CLEAN_TARGET=%~1"
powershell -NoProfile -Command "$root=(Get-Location).Path; $target=[IO.Path]::GetFullPath([IO.Path]::Combine($root,$env:PRACTIKA_CLEAN_TARGET)); if(-not $target.StartsWith($root.TrimEnd('\')+'\',[StringComparison]::OrdinalIgnoreCase)){throw 'Destino fuera del proyecto'}; Remove-Item -LiteralPath $target -Recurse -Force -ErrorAction Stop" >nul 2>&1
if exist "%~1\" (
    echo     [aviso] No se pudo eliminar por completo: %~1
) else (
    echo     OK
)
exit /b 0

:size_mb
set "%~1=0"
for /f "usebackq delims=" %%A in (`powershell -NoProfile -Command "$t=0; foreach($p in ($env:TARGETS -split ' ')){ if(Test-Path -LiteralPath $p){ foreach($f in (Get-ChildItem -LiteralPath $p -Recurse -File -Force -ErrorAction SilentlyContinue)){ $t += $f.Length } } }; foreach($pattern in ($env:FILES -split ' ')){ foreach($f in (Get-ChildItem -Path $pattern -File -Force -ErrorAction SilentlyContinue)){ $t += $f.Length } }; [int]($t/1MB)"`) do set "%~1=%%A"
exit /b 0
