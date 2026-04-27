@echo off
REM ===================================================================
REM   Run a client (interactive mode)
REM   Usage: run-client.bat [host] [port] [name]
REM   Defaults: localhost, 5000, random name
REM ===================================================================

set HOST=localhost
set PORT=5000
set NAME=Client-%RANDOM%

if not "%1"=="" set HOST=%1
if not "%2"=="" set PORT=%2
if not "%3"=="" set NAME=%3

echo Connecting to %HOST%:%PORT% as %NAME%...
java -cp out client.Client %HOST% %PORT% %NAME%
