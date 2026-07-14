@echo off
echo Compiling ATM Simulator...
javac -cp "lib\flatlaf.jar" src\*.java

if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed!
    pause
    exit /b %ERRORLEVEL%
)

echo Starting ATM Simulator...
java -cp "lib\flatlaf.jar;src" Main
pause
