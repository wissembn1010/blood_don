@echo off
title ISIMG Don du Sang - API Spring Boot
setlocal

rem --- JDK 17+ : JDK installe par IntelliJ dans %USERPROFILE%\.jdks
if exist "%USERPROFILE%\.jdks\ms-21.0.10\bin\java.exe" (
    set "JAVA_HOME=%USERPROFILE%\.jdks\ms-21.0.10"
) else if exist "%USERPROFILE%\.jdks\jbr-17.0.14\bin\java.exe" (
    set "JAVA_HOME=%USERPROFILE%\.jdks\jbr-17.0.14"
)
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"

rem --- Maven : celui du PATH, sinon celui fourni avec IntelliJ IDEA
set "MVN=mvn"
where mvn >nul 2>&1
if errorlevel 1 (
    for /d %%I in ("%ProgramFiles%\JetBrains\IntelliJ IDEA*") do (
        if exist "%%I\plugins\maven\lib\maven3\bin\mvn.cmd" set "MVN=%%I\plugins\maven\lib\maven3\bin\mvn.cmd"
    )
)

rem --- Port : 8080 par defaut, 8081 si 8080 est deja occupe par une autre application
set "PORT=8080"
netstat -ano | findstr /R /C:":8080 .*LISTENING" >nul && set "PORT=8081"

echo JAVA_HOME = %JAVA_HOME%
echo Maven     = %MVN%
echo Port      = %PORT%
echo Swagger UI : http://localhost:%PORT%/swagger-ui/index.html
echo.
cd /d "%~dp0api"
call "%MVN%" spring-boot:run "-Dspring-boot.run.arguments=--server.port=%PORT%"
echo.
echo Le serveur s'est arrete. Appuyez sur une touche pour fermer.
pause >nul
