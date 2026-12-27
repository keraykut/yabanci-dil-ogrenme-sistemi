@echo off
cd /d "%~dp0"
set "JBIN="

rem javac PATH'te varsa onu kullan
where javac >nul 2>nul
if not errorlevel 1 goto derle

rem Yoksa JDK'nin kurulu olabilecegi klasorlere bak (IntelliJ'in indirdigi JDK dahil)
for /d %%D in ("%USERPROFILE%\.jdks\*" "%ProgramFiles%\Java\jdk*" "%ProgramFiles%\Eclipse Adoptium\jdk*") do (
    if not defined JBIN if exist "%%~D\bin\javac.exe" set "JBIN=%%~D\bin\"
)
if not defined JBIN if exist "%JAVA_HOME%\bin\javac.exe" set "JBIN=%JAVA_HOME%\bin\"
if not defined JBIN (
    echo JDK bulunamadi. JDK 17 ya da ustunu kurun.
    pause
    exit /b 1
)

:derle
"%JBIN%javac" -encoding UTF-8 -d out src\dil\*.java src\dil\dao\*.java src\dil\ui\*.java
if errorlevel 1 (pause & exit /b 1)
"%JBIN%java" -cp "out;lib/*" dil.Main
if errorlevel 1 pause
