@echo off
setlocal
cd /d "%~dp0"
where dotnet >nul 2>nul
if not errorlevel 1 (
  dotnet build DragonEtch.Windows.csproj -c Release
  if not errorlevel 1 exit /b 0
  echo Trying Windows .NET Framework compiler instead.
)
set "FX=%WINDIR%\Microsoft.NET\Framework64\v4.0.30319"
if not exist "%FX%\csc.exe" set "FX=%WINDIR%\Microsoft.NET\Framework\v4.0.30319"
if not exist "%FX%\csc.exe" (
 echo No supported compiler found. Install the official .NET 10 SDK from https://dotnet.microsoft.com/download/dotnet/10.0 and retry.
 exit /b 1
)
if not exist "%FX%\WPF\PresentationFramework.dll" (
 echo WPF framework files unavailable; install the .NET 10 SDK and retry.
 exit /b 1
)
if not exist out mkdir out
"%FX%\csc.exe" /nologo /target:exe /out:out\CoreTests.exe PhotoCore.cs CoreTests.cs
if errorlevel 1 exit /b 1
out\CoreTests.exe
if errorlevel 1 exit /b 1
"%FX%\csc.exe" /nologo /target:winexe /out:out\DragonEtch.Windows.exe /r:"%FX%\WPF\WindowsBase.dll" /r:"%FX%\WPF\PresentationCore.dll" /r:"%FX%\WPF\PresentationFramework.dll" /r:System.Xaml.dll /r:System.Core.dll PhotoCore.cs Program.cs
if errorlevel 1 exit /b 1
echo Built out\DragonEtch.Windows.exe
