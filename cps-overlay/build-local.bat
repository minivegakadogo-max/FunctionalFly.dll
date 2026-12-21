@echo off
setlocal EnableExtensions
cd /d "%~dp0"

set "VSWHERE=%ProgramFiles(x86)%\Microsoft Visual Studio\Installer\vswhere.exe"
if not exist "%VSWHERE%" goto :missing

set "VSROOT="
for /f "usebackq tokens=*" %%I in (`"%VSWHERE%" -latest -products * -requires Microsoft.VisualStudio.Component.VC.Tools.x86.x64 -property installationPath`) do set "VSROOT=%%I"
if not defined VSROOT goto :missing

call "%VSROOT%\Common7\Tools\VsDevCmd.bat" -arch=x64 -host_arch=x64 -no_logo
if errorlevel 1 goto :failed

if not exist build\CpsOverlay mkdir build\CpsOverlay
cl /nologo /LD /MT /O2 /EHsc /std:c++20 /utf-8 /W4 /Fo"build\CpsOverlay\CpsOverlay.obj" src\CpsOverlay.cpp /Fe:"build\CpsOverlay\CpsOverlay.dll"
if errorlevel 1 goto :failed

copy /y manifest.json build\CpsOverlay\manifest.json >nul
if errorlevel 1 goto :failed

echo.
echo [OK] build\CpsOverlay\ contains the DLL and manifest.
exit /b 0

:missing
echo [ERROR] Visual Studio with the MSVC x64 C++ workload was not found.
exit /b 1

:failed
echo [ERROR] Build failed. Review the compiler output above.
exit /b 1
