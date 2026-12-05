@echo off
echo ================================
echo     Grading Application
echo ================================

REM Create output directory if it doesn't exist
if not exist out mkdir out

REM Compile all Java source files
echo Compiling Java files...

dir /s /b src\*.java > sources.txt

javac -cp "lib\sqlite-jdbc-3.54.1.0.jar" -d out @sources.txt

if errorlevel 1 (
    echo.
    echo Compilation failed!
    del sources.txt
    pause
    exit /b 1
)

REM Run application
echo.
echo Starting application...

java -cp "out;lib\sqlite-jdbc-3.54.1.0.jar" Main

del sources.txt

pause