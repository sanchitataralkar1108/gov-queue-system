@echo off
title GovQueue Spring Boot Backend (H2 Profile)
echo ============================================================
echo Starting GovQueue Management System in Instant H2 Mode
echo (Zero-Configuration, No PostgreSQL Setup Required)
echo ============================================================
echo REST APIs:   http://localhost:8080/api/offices
echo H2 Console:  http://localhost:8080/h2-console
echo.
"%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.16-bin\5grr65jo27hi51sujmtcldfovl\apache-maven-3.9.16\bin\mvn.cmd" spring-boot:run -Dspring-boot.run.profiles=h2
pause
