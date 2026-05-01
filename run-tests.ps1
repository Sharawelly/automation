# Run this script to execute all tests and open Allure report
$mvn = "$env:USERPROFILE\maven\apache-maven-3.9.6\bin\mvn.cmd"

Write-Host "Running tests..." -ForegroundColor Cyan
& $mvn clean test

Write-Host "`nOpening Allure report..." -ForegroundColor Green
& $mvn allure:serve
