@echo off
cd /d "%~dp0"

if not exist "lib\flatlaf-3.4.jar" (
    echo Downloading FlatLaf theme...
    mkdir lib 2>nul
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/formdev/flatlaf/3.4/flatlaf-3.4.jar' -OutFile 'lib\flatlaf-3.4.jar'"
)

javac -cp "lib/*" -d bin src\*.java
if %errorlevel% neq 0 (
    echo Compilation failed.
    pause
    exit /b %errorlevel%
)

java -cp "bin;lib/*" SimulatorGUI
