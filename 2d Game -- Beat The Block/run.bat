@echo off
setlocal

set "PROJECT_DIR=%~dp0"
set "OUT_DIR=%PROJECT_DIR%out"

where javac >nul 2>nul
if errorlevel 1 (
    echo Java compiler not found. Install a JDK and add its bin folder to PATH.
    exit /b 1
)

if not exist "%PROJECT_DIR%src" (
    echo Project source folder not found: "%PROJECT_DIR%src"
    exit /b 1
)

if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"

set "SOURCES_FILE=%TEMP%\beat-the-block-sources-%RANDOM%.txt"
for /r "%PROJECT_DIR%src" %%F in (*.java) do echo "%%F">>"%SOURCES_FILE%"

javac -encoding UTF-8 -d "%OUT_DIR%" @"%SOURCES_FILE%"
set "COMPILE_RESULT=%ERRORLEVEL%"
del "%SOURCES_FILE%"
if not "%COMPILE_RESULT%"=="0" exit /b %COMPILE_RESULT%

java -cp "%OUT_DIR%;%PROJECT_DIR%" src.main.main
