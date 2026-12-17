@echo off
rem Compile les fichiers de src puis ouvre l'application
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
  echo Java JDK introuvable. Installez un JDK 8 ou plus recent, puis relancez.
  pause
  exit /b 1
)
if not exist build mkdir build
javac -encoding UTF-8 -cp "lib/*" -d build src\*.java
if errorlevel 1 (
  pause
  exit /b 1
)
java -cp "build;lib/*" FenetrePrincipale
if errorlevel 1 pause
