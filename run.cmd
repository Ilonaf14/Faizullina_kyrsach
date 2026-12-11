@echo off
setlocal
cd /d "%~dp0"

if not defined JAVA_HOME (
    for /d %%d in ("C:\Program Files\JetBrains\IntelliJ IDEA*") do (
        if exist "%%d\jbr\bin\java.exe" set "JAVA_HOME=%%d\jbr"
    )
)
if not defined JAVA_HOME (
    for /d %%d in ("C:\Program Files\Eclipse Adoptium\jdk-*") do set "JAVA_HOME=%%d"
)
if not defined JAVA_HOME (
    for /d %%d in ("C:\Program Files\Java\jdk-*") do set "JAVA_HOME=%%d"
)
if not defined JAVA_HOME (
    for /d %%d in ("C:\Program Files\Amazon Corretto\jdk*") do set "JAVA_HOME=%%d"
)

if not defined JAVA_HOME (
    echo JDK not found. Install JDK 17+ or run the project from IntelliJ IDEA.
    pause
    exit /b 1
)

echo Using JDK: %JAVA_HOME%
echo Starting ProviderSystem...
call mvnw.cmd -o javafx:run
pause
