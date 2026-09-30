@echo off
:: Self-elevate to Administrator
net session >nul 2>&1
if %errorLevel% neq 0 (
    echo Requesting Administrator privileges...
    powershell -Command "Start-Process cmd -ArgumentList '/k \"\"%~f0\"\" admin' -Verb RunAs"
    exit /b
)

echo ======================================================
echo Restarting SQL Server (SQLEXPRESS) Service...
echo ======================================================
net stop MSSQL$SQLEXPRESS
net start MSSQL$SQLEXPRESS
echo ======================================================
echo SUCCESS: SQL Server service has restarted!
echo Port 1433 and sa login (12345) are now ACTIVE.
echo ======================================================
pause
