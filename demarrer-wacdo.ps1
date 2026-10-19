$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$env:JAVA_HOME = Join-Path $env:LOCALAPPDATA 'Programs\Wacdo-JDK21'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

# MySQL est maintenant un service Windows, sans Docker.
$mysqlService = Get-Service -Name 'MySQL84' -ErrorAction Stop
if ($mysqlService.Status -ne 'Running') {
    throw 'Le service MySQL84 est arrêté. Démarrez-le avant de lancer Wacdo.'
}

# Saisie locale masquée : le mot de passe ne figure pas dans le code.
$wacdoPassword = Read-Host 'Mot de passe MySQL du compte root' -AsSecureString
$previousPassword = $env:WACDO_DB_PASSWORD
try {
    $env:WACDO_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $wacdoPassword).Password
    Write-Host 'Wacdo : http://localhost:8080/fonctions'
    Write-Host 'Identifiant web : user. Son mot de passe temporaire apparaît dans le journal de démarrage.'
    & .\mvnw.cmd spring-boot:run
    if ($LASTEXITCODE -ne 0) { throw 'Le démarrage de Wacdo a échoué. Consultez le journal ci-dessus.' }
}
finally {
    $env:WACDO_DB_PASSWORD = $previousPassword
    $wacdoPassword.Dispose()
}
