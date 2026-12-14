@echo off
title GovQueue Frontend Server
echo ===================================================
echo   GovQueue System - Frontend HTTP Server
echo ===================================================
echo.
echo Running on port 3000 across all network interfaces...
echo - Laptop browser: http://localhost:3000
echo - Phone browser:   http://[YOUR_IP]:3000
echo.
echo Press Ctrl+C to stop.
echo.

cd frontend
python -m http.server 3000 --bind 0.0.0.0
