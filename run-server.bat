@echo off
REM ===================================================================
REM   Run the server
REM   Usage: run-server.bat [port] [workerThreads]
REM   Default: port 5000, worker threads = number of CPU cores
REM ===================================================================

set PORT=5000
set WORKERS=

if not "%1"=="" set PORT=%1
if not "%2"=="" set WORKERS=%2

echo Starting server on port %PORT%...
java -cp out server.Server %PORT% %WORKERS%
