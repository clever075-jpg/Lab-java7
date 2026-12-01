@echo off
chcp 65001 >nul
cd /d "%~dp0"

call build.bat --nopause
if %ERRORLEVEL% NEQ 0 exit /b 1

if not exist out\test mkdir out\test
echo === Компиляция и запуск тестов ===
javac -encoding UTF-8 -cp out\client -d out\test test\Lab7Test.java
if %ERRORLEVEL% NEQ 0 goto :error

java -ea -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "out\test;out\client" test.Lab7Test
if %ERRORLEVEL% NEQ 0 goto :error

if "%~1" NEQ "--nopause" pause
exit /b 0

:error
echo ТЕСТЫ ЗАВЕРШИЛИСЬ С ОШИБКОЙ!
if "%~1" NEQ "--nopause" pause
exit /b 1
