@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"

set SRC=src
set OUT=out

echo === Раздельная компиляция модулей лабораторной работы №7 ===

if exist %OUT% rmdir /s /q %OUT%
mkdir %OUT%\client
mkdir %OUT%\server_sequential
mkdir %OUT%\server_parallel

echo [1/3] Компиляция модуля клиента...
javac -encoding UTF-8 -d %OUT%\client ^
  %SRC%\matrix\Matrix.java ^
  %SRC%\client\MatrixClient.java
if %ERRORLEVEL% NEQ 0 goto :error

echo [2/3] Компиляция модуля последовательного сервера...
javac -encoding UTF-8 -d %OUT%\server_sequential ^
  %SRC%\matrix\Matrix.java ^
  %SRC%\server_sequential\SequentialServer.java
if %ERRORLEVEL% NEQ 0 goto :error

echo [3/3] Компиляция модуля параллельного сервера...
javac -encoding UTF-8 -d %OUT%\server_parallel ^
  %SRC%\matrix\Matrix.java ^
  %SRC%\server_parallel\ParallelServer.java
if %ERRORLEVEL% NEQ 0 goto :error

echo.
echo Сборка всех 3 модулей завершена успешно!
echo   - %OUT%\client
echo   - %OUT%\server_sequential
echo   - %OUT%\server_parallel
echo.
echo Для запуска используйте:
echo   run_server_sequential.bat  — последовательный сервер (Задание 2)
echo   run_server_parallel.bat    — параллельный сервер    (Задание 3)
echo   run_client.bat             — клиент с GUI на Swing  (Задание 1)
echo.
if "%~1" NEQ "--nopause" pause
exit /b 0

:error
echo ОШИБКА при компиляции!
if "%~1" NEQ "--nopause" pause
exit /b 1
