@echo off
javac -d out src\*.java || (pause & exit /b)
java -cp "out;lib\*" Main
pause
