@echo off
echo ============================================================
echo  PexLine Client - Setup and Build Script
echo ============================================================
echo.
echo IMPORTANT: You need Java 8 (JDK 1.8) to build this mod!
echo If you have Java 8 installed, set JAVA_HOME before running:
echo   set JAVA_HOME=C:\Program Files\Java\jdk1.8.0_xxx
echo.
echo Step 1: Downloading gradle-wrapper.jar...
powershell -Command "Invoke-WebRequest -Uri 'https://github.com/gradle/gradle/raw/v2.14.1/gradle/wrapper/gradle-wrapper.jar' -OutFile 'gradle\wrapper\gradle-wrapper.jar'" 2>nul
if not exist "gradle\wrapper\gradle-wrapper.jar" (
    echo Trying alternative download...
    powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://downloads.gradle-dn.com/distributions/gradle-2.14-bin.zip' -OutFile 'gradle-2.14-bin.zip'"
    echo Please manually extract gradle-2.14-bin.zip and copy gradle-wrapper.jar to gradle\wrapper\
    pause
    exit /b 1
)
echo gradle-wrapper.jar downloaded!
echo.
echo Step 2: Setting up Forge workspace (downloads MC and Forge)...
echo This will take a while on first run...
call gradlew.bat setupDecompWorkspace --refresh-dependencies
if errorlevel 1 (
    echo Setup failed! Make sure you have Java 8 and internet access.
    pause
    exit /b 1
)
echo.
echo Step 3: Building mod...
call gradlew.bat build
if errorlevel 1 (
    echo Build failed! Check errors above.
    pause
    exit /b 1
)
echo.
echo ============================================================
echo  BUILD SUCCESSFUL!
echo  Your mod JAR is in: build\libs\PexlineClient-1.0.0.jar
echo  Copy it to your .minecraft\mods\ folder for Forge 1.8.9
echo ============================================================
pause
