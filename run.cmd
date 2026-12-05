@echo off
REM TP18 - Service gRPC Spring Boot (port 9090)
setlocal
cd /d "%~dp0"
mvn -q -B package -DskipTests
if errorlevel 1 exit /b 1
java -jar target\ms-banque-grpc.jar
endlocal
