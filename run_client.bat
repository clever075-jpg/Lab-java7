@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo === Клиент (Swing GUI) ===
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out\client client.MatrixClient
pause
