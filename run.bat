@echo off
rem Campfire - compile every package into out\ and start the app.
setlocal
cd /d "%~dp0"

if not exist "out" mkdir "out"
if not exist "data" mkdir "data"

echo Compiling Campfire...
dir /s /b "src\*.java" > "out\sources.txt"
javac -d "out" "@out\sources.txt"
if errorlevel 1 (
    echo.
    echo Compilation failed. Please fix the errors above.
    pause
    exit /b 1
)

echo Starting Campfire...
java -cp "out" campfire.app.Main
endlocal
