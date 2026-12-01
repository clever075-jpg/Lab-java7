@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo === Параллельный сервер (Задание 3) ===
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out\server_parallel server_parallel.ParallelServer
pause
