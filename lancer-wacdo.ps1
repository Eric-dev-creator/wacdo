$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
if (-not (Test-Path -LiteralPath "$env:JAVA_HOME\bin\java.exe")) {
    $jdkWacdo = Join-Path $env:LOCALAPPDATA 'Programs\Wacdo-JDK21'
    if (Test-Path -LiteralPath "$jdkWacdo\bin\java.exe") { $env:JAVA_HOME = $jdkWacdo }
}
Write-Host 'Wacdo : http://127.0.0.1:8081/login - base locale, sans Aiven.'
Write-Host 'Premier lancement : choisir une adresse et un mot de passe administrateur.'
Write-Host 'Si un administrateur existe deja, laisser l adresse vide pour utiliser ce compte.'
$ancienEmailWacdo = $env:WACDO_ADMIN_EMAIL
$ancienSecretWacdo = $env:WACDO_ADMIN_PASSWORD
try {
    $emailWacdo = Read-Host 'Email du premier administrateur (ou Entree)'
    $env:WACDO_ADMIN_EMAIL = $emailWacdo
    $env:WACDO_ADMIN_PASSWORD = ''
    if ($emailWacdo) {
        $secretWacdo = Read-Host 'Mot de passe (12 caracteres minimum, 72 octets UTF-8 maximum)' -AsSecureString
        $pointeurWacdo = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secretWacdo)
        try { $env:WACDO_ADMIN_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointeurWacdo) }
        finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointeurWacdo); $secretWacdo.Dispose() }
    }
    & .\mvnw.cmd -B spring-boot:run '-Dspring-boot.run.profiles=demo'
} finally {
    $env:WACDO_ADMIN_EMAIL = $ancienEmailWacdo
    $env:WACDO_ADMIN_PASSWORD = $ancienSecretWacdo
}
