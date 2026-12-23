@echo off
rem Backs up the CarPark 3.1 database to a new dated file on every run.
rem Existing backups are never overwritten or deleted.
setlocal

set "PG_DUMP=C:\Users\rommc\AppData\Local\Programs\pgAdmin 4\v7\runtime\pg_dump.exe"
set "DB_NAME=car_park31"
set "BACKUP_DIR=C:\temp"

if not exist "%PG_DUMP%" goto no_pg_dump
if not exist "%BACKUP_DIR%\" mkdir "%BACKUP_DIR%"

set "STAMP="
for /f %%i in ('powershell -NoProfile -Command "Get-Date -Format yyyyMMdd_HHmmss"') do set "STAMP=%%i"
if not defined STAMP goto no_stamp
set "BACKUP_FILE=%BACKUP_DIR%\%DB_NAME%_%STAMP%.backup"

"%PG_DUMP%" --file "%BACKUP_FILE%" --host "localhost" --port "5433" --username "postgres" --no-password --format=c --large-objects --verbose "%DB_NAME%"
if errorlevel 1 goto failed

echo Backup saved: %BACKUP_FILE%
exit /b 0

:no_pg_dump
echo ERROR: pg_dump not found: %PG_DUMP%
exit /b 1

:no_stamp
echo ERROR: could not read the date and time. No backup was made.
exit /b 1

:failed
if exist "%BACKUP_FILE%" del "%BACKUP_FILE%"
echo ERROR: backup of %DB_NAME% failed. No backup was saved.
exit /b 1
