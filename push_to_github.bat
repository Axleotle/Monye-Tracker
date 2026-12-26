@echo off
cd /d "%~dp0"
git push -u origin main --force
echo.
echo If the push succeeded, open https://github.com/Axleotle/Monye-Tracker/actions to download your APK.
pause
