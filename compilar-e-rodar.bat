@echo off
REM Script para compilar e executar a Agenda Telefonica (Windows).
REM Uso: clique duas vezes ou rode "compilar-e-rodar.bat" no Prompt de Comando.

cd /d "%~dp0"

set JAR=lib\postgresql-42.7.4.jar

echo ^>^> Compilando...
if not exist bin mkdir bin
javac -cp "%JAR%" -d bin src\*.java
if errorlevel 1 goto fim

echo ^>^> Executando...
REM No classpath do Windows, ';' separa as entradas.
java -cp "bin;%JAR%" AgendaTeste

:fim
pause
