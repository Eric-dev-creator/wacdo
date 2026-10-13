$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$env:JAVA_HOME = Join-Path $env:LOCALAPPDATA 'Programs\Wacdo-JDK21'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$secretFile = Join-Path $env:LOCALAPPDATA 'Wacdo\mysql.env'
$passwordLine = Get-Content -LiteralPath $secretFile | Where-Object { $_ -match '^MYSQL_PASSWORD=' } | Select-Object -First 1
if (!$passwordLine) { throw 'Mot de passe MySQL introuvable dans mysql.env.' }
$env:WACDO_DB_PASSWORD = $passwordLine.Substring('MYSQL_PASSWORD='.Length)
docker start wacdo-mysql | Out-Null
if ($LASTEXITCODE -ne 0) { throw 'Ouvrez Docker Desktop puis relancez ce script.' }
Write-Host 'Wacdo : http://localhost:8080/fonctions'
Write-Host 'Identifiant : user. Le mot de passe temporaire apparaît dans le journal de démarrage.'
& .\mvnw.cmd spring-boot:run
