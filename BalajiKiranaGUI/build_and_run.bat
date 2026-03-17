@echo off
echo --- COMPILING PROJECT ---
javac --module-path "C:\sw\javafx-sdk-17.0.16\lib" --module-source-path src -d out --module com.balajikirana

REM Check if compilation was successful
if %errorlevel% neq 0 (
    echo COMPILE FAILED!
    exit /b %errorlevel%
)

echo --- COPYING RESOURCES ---
xcopy "src\com.balajikirana\view" "out\com.balajikirana\view" /E /I /Y
xcopy "src\com.balajikirana\icon.png" "out\com.balajikirana" /Y
xcopy "src\com.balajikirana\styles.css" "out\com.balajikirana" /Y

echo --- RUNNING APPLICATION ---
java --module-path "out;C:\sw\javafx-sdk-17.0.16\lib" --module com.balajikirana/com.balajikirana.App

echo --- APPLICATION CLOSED ---
