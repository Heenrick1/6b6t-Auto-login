@echo off
echo === Minecraft 26.1.2 (JDK 25) ===
cd /d "%~dp0mc-26.1.2"
call gradlew build
echo.
echo === Minecraft 26.2 / 26.2.1 (JDK 25) ===
cd /d "%~dp0mc-26.2"
call gradlew build
echo.
echo === Minecraft 26.3 (JDK 25) ===
cd /d "%~dp0mc-26.3"
call gradlew build
echo.
echo === Minecraft 1.21.11 (JDK 21+) ===
cd /d "%~dp0mc-1.21.11"
call gradlew build
echo.
echo Done. Jars are in each folder's build\libs
pause
