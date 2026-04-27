@echo off
REM ===================================================================
REM   Run performance benchmark
REM   Usage: run-benchmark.bat [host] [port] [numClients] [tasksPerClient]
REM   Defaults: localhost, 5000, 5 clients, 20 tasks each
REM
REM   Make sure the server is running before launching this!
REM ===================================================================

set HOST=localhost
set PORT=5000
set CLIENTS=5
set TASKS=20

if not "%1"=="" set HOST=%1
if not "%2"=="" set PORT=%2
if not "%3"=="" set CLIENTS=%3
if not "%4"=="" set TASKS=%4

echo Benchmarking %HOST%:%PORT% with %CLIENTS% clients x %TASKS% tasks...
java -cp out performance.PerformanceTest %HOST% %PORT% %CLIENTS% %TASKS%
