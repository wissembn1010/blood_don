@echo off
title Publication sur GitHub - wissembn1010/blood_don
setlocal
cd /d "%~dp0"
where git >nul 2>&1
if errorlevel 1 (
    echo Git n'est pas installe. Installez-le depuis https://git-scm.com puis relancez ce fichier.
    pause >nul
    exit /b 1
)
if not exist ".git" git init
git config user.name >nul 2>&1 || git config user.name "wissembn1010"
git config user.email >nul 2>&1 || git config user.email "wissembn1010@users.noreply.github.com"
git add -A
git commit -m "Projet SOA : API REST ISIMG Don du Sang (Spring Boot, Swagger, securite Basic, client Python, Postman, interface web)"
git branch -M main
git remote remove origin >nul 2>&1
git remote add origin https://github.com/wissembn1010/blood_don.git
git push -u origin main
echo.
if errorlevel 1 (
    echo La publication a echoue : lisez le message ci-dessus.
) else (
    echo Termine : https://github.com/wissembn1010/blood_don
)
echo Appuyez sur une touche pour fermer.
pause >nul
