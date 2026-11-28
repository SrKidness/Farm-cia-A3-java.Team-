@echo off
setlocal
chcp 65001 >nul
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
    echo Instale o JDK 17 ou superior e configure o PATH para java e javac.
    pause
    exit /b 1
)
if not exist out mkdir out
javac -encoding UTF-8 --release 17 -d out @fontes.txt
if errorlevel 1 (
    echo Falha na compilacao. Confira a versao do JDK e as mensagens acima.
    pause
    exit /b 1
)
java -Dfile.encoding=UTF-8 -cp out farmacia.Main
pause
