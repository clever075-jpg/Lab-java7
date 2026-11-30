@echo off
chcp 65001 >nul
setlocal

set SRC=src
set OUT=out
set CLASSES=%OUT%\classes

echo === Сборка проекта ===

if not exist %OUT% mkdir %OUT%
if not exist %CLASSES% mkdir %CLASSES%

echo Компиляция...
javac -encoding UTF-8 -d %CLASSES% ^
  %SRC%\matrix\Matrix.java ^
  %SRC%\server_sequential\SequentialServer.java ^
  %SRC%\server_parallel\ParallelServer.java ^
  %SRC%\client\MatrixClient.java

if %ERRORLEVEL% NEQ 0 (
    echo ОШИБКА при компиляции!
    pause
    exit /b 1
)

echo Сборка завершена успешно!
echo.
echo Для запуска используйте:
echo   run_server_sequential.bat  — последовательный сервер
echo   run_server_parallel.bat    — параллельный сервер
echo   run_client.bat             — клиент (GUI)
echo.
pause
