@echo off
echo ===================================================
echo   GovQueue System - Network IP Address Finder
echo ===================================================
echo.
echo Your current Laptop IP addresses:
ipconfig | findstr /i "IPv4"
echo.
echo To open on your mobile phone (connected to same Wi-Fi/Hotspot):
echo Open Chrome/Safari on your phone and go to:
echo   http://[YOUR-IP]:3000
echo.
echo (e.g. if your IP is 192.168.0.103, enter: http://192.168.0.103:3000)
echo ===================================================
pause
