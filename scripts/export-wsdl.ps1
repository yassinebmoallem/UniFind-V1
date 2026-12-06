 
Set-Location (Split-Path -Parent $PSScriptRoot)
Invoke-WebRequest -Uri "http://localhost:8081/ws/matching?wsdl" -OutFile "src\main\resources\wsdl\matching.wsdl"
Write-Host "WSDL saved to src\main\resources\wsdl\matching.wsdl"
