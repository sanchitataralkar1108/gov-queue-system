@echo off
title GovQueue Spring Boot Backend (Java 17 + H2 Database)
echo ============================================================
echo   Starting GovQueue System (Spring Boot + Embedded H2)
echo ============================================================
echo.
echo Application URL:  http://localhost:8080
echo Citizen Portal:   http://localhost:8080/citizen/
echo Staff Login:      http://localhost:8080/staff/
echo Admin Console:    http://localhost:8080/admin/
echo H2 SQL Console:   http://localhost:8080/h2-console
echo.
echo Launching pre-built JAR...
java -jar backend\target\gov-queue-system-1.0.0.jar
pause
