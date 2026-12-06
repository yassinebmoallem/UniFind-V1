 
param([string]$User = "root")
Set-Location (Split-Path -Parent $PSScriptRoot)
 
Get-Content -Raw -Encoding UTF8 database\schema.sql | mysql -u $User -p
Get-Content -Raw -Encoding UTF8 database\seed.sql   | mysql -u $User -p
