@echo off
chcp 65001 >nul
echo === Клиент ===
java -cp out\classes client.MatrixClient
pause
