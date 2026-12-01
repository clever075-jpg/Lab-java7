@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo === Последовательный сервер (Задание 2) ===
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out\server_sequential server_sequential.SequentialServer
pause
