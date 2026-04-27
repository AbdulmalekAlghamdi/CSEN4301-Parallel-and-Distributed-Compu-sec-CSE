@echo off
REM ===================================================================
REM   Build script for Distributed Task Processing System
REM ===================================================================

echo Compiling source files...

if not exist out mkdir out

javac -d out ^
    src\common\*.java ^
    src\tasks\*.java ^
    src\server\*.java ^
    src\client\*.java ^
    src\performance\*.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo BUILD FAILED!
    exit /b %ERRORLEVEL%
)

echo.
echo Build successful! Class files are in the 'out' directory.
echo.
echo Run the server with:    run-server.bat
echo Run a client with:      run-client.bat
echo Run benchmark with:     run-benchmark.bat
