@echo off
chcp 65001 >nul
echo === Параллельный сервер ===
java -cp out\classes server_parallel.ParallelServer
pause
