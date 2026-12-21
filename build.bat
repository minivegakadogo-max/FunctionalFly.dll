@echo off
setlocal EnableExtensions
cd /d "%~dp0"

echo ============================================================
echo SurvivalFly - LeviLamina 26.60.14 API / Windows x64
echo ============================================================

where xmake >nul 2>nul
if errorlevel 1 (
    echo [ERROR] xmake is missing. Install XMake 3.0.0 or newer.
    goto :failed
)
where git >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Git is missing or not in PATH.
    goto :failed
)

set "VSWHERE=%ProgramFiles(x86)%\Microsoft Visual Studio\Installer\vswhere.exe"
if not exist "%VSWHERE%" (
    echo [ERROR] Visual Studio 2022 / Build Tools with C++ workload was not found.
    goto :failed
)

set "VSROOT="
for /f "usebackq tokens=*" %%I in (`"%VSWHERE%" -latest -products * -requires Microsoft.VisualStudio.Component.VC.Tools.x86.x64 -property installationPath`) do set "VSROOT=%%I"
if not defined VSROOT (
    echo [ERROR] MSVC x64 build tools were not found.
    goto :failed
)

call "%VSROOT%\Common7\Tools\VsDevCmd.bat" -arch=x64 -host_arch=x64 -no_logo
if errorlevel 1 goto :failed

where clang-cl >nul 2>nul
if errorlevel 1 (
    echo [ERROR] clang-cl is missing. Install LLVM 22 and add its bin folder to PATH.
    goto :failed
)

if not exist build mkdir build

echo [1/2] Configuring LeviLamina client x64...
xmake f -c -y -p windows -a x64 -m release --target_type=client
if errorlevel 1 goto :failed

echo [2/2] Building SurvivalFly...
xmake -v -y > "build\build.log" 2>&1
if errorlevel 1 (
    echo [ERROR] Build failed. Last 100 lines:
    powershell -NoProfile -Command "Get-Content 'build/build.log' -Tail 100"
    goto :failed
)

set "BUILT_DLL="
for /r "bin" %%F in (SurvivalFly.dll) do set "BUILT_DLL=%%F"
if not defined BUILT_DLL (
    echo [ERROR] SurvivalFly.dll was not found.
    goto :failed
)

if not exist "dist\SurvivalFly" mkdir "dist\SurvivalFly"
copy /y "%BUILT_DLL%" "dist\SurvivalFly\SurvivalFly.dll" >nul
copy /y "manifest.json" "dist\SurvivalFly\manifest.json" >nul

echo.
echo [SUCCESS] dist\SurvivalFly contains the DLL and manifest.
exit /b 0

:failed
echo.
echo [FAILED] No working DLL was produced.
echo Review build\build.log.
exit /b 1
