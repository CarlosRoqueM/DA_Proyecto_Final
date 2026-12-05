@echo off
cd /d "%~dp0"
if not exist build\classes\UTIL\ModeloKnn.class (
  echo Primero ejecute Clean and Build en NetBeans 8.2.
  pause
  exit /b 1
)
if not exist build\test-classes mkdir build\test-classes
javac -cp "build\classes" -d "build\test-classes" "test\PruebasFuncionales.java"
if errorlevel 1 (echo Error de compilacion de pruebas. & pause & exit /b 1)
java -cp "build\classes;build\test-classes" PruebasFuncionales
pause
