@echo off
title GovQueue Spring Boot Backend (H2 Database)
echo ============================================================
echo Starting GovQueue Management System (Spring Boot + Java 17)
echo ============================================================
echo Portal URL:   http://localhost:8080
echo REST APIs:    http://localhost:8080/api/offices
echo H2 Console:   http://localhost:8080/h2-console
echo.
"%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.16-bin\5grr65jo27hi51sujmtcldfovl\apache-maven-3.9.16\bin\mvn.cmd" spring-boot:run
pause
