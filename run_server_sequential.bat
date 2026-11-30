@echo off
chcp 65001 >nul
echo === Последовательный сервер ===
java -cp out\classes server_sequential.SequentialServer
pause
