@echo off
setlocal EnableExtensions
cd /d "%~dp0"

where xmake >nul 2>nul
if errorlevel 1 (
    echo [ERROR] XMake 3.0+ is missing.
    exit /b 1
)
where git >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Git is missing or not in PATH.
    exit /b 1
)

set "VSWHERE=%ProgramFiles(x86)%\Microsoft Visual Studio\Installer\vswhere.exe"
if not exist "%VSWHERE%" (
    echo [ERROR] Visual Studio 2022 / Build Tools with C++ workload was not found.
    exit /b 1
)

set "VSROOT="
for /f "usebackq tokens=*" %%I in (`"%VSWHERE%" -latest -products * -requires Microsoft.VisualStudio.Component.VC.Tools.x86.x64 -property installationPath`) do set "VSROOT=%%I"
if not defined VSROOT (
    echo [ERROR] MSVC x64 build tools were not found.
    exit /b 1
)

call "%VSROOT%\Common7\Tools\VsDevCmd.bat" -arch=x64 -host_arch=x64 -no_logo
if errorlevel 1 exit /b 1

where clang-cl >nul 2>nul
if errorlevel 1 (
    echo [ERROR] LLVM 22 clang-cl is missing from PATH.
    exit /b 1
)

if not exist build mkdir build
xmake f -c -y -p windows -a x64 -m release --target_type=client
if errorlevel 1 exit /b 1

xmake -v -y > "build\build.log" 2>&1
if errorlevel 1 (
    powershell -NoProfile -Command "Get-Content 'build/build.log' -Tail 100"
    exit /b 1
)

set "BUILT_DLL="
for /r "bin" %%F in (ForceFly.dll) do set "BUILT_DLL=%%F"
if not defined BUILT_DLL (
    echo [ERROR] ForceFly.dll was not produced.
    exit /b 1
)

if not exist dist\ForceFly mkdir dist\ForceFly
copy /y "%BUILT_DLL%" dist\ForceFly\ForceFly.dll >nul
copy /y manifest.json dist\ForceFly\manifest.json >nul

echo [OK] dist\ForceFly contains the DLL and manifest.
exit /b 0
