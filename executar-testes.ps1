$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$mavenLocal = Join-Path $PSScriptRoot '../../.tools/apache-maven-3.9.9/bin/mvn.cmd'
$jdkLocal = Join-Path $PSScriptRoot '../../.tools/jdk17'
if (Test-Path -LiteralPath $jdkLocal) {
    $env:JAVA_HOME = (Resolve-Path -LiteralPath $jdkLocal).Path
}
$mavenInstalado = Get-Command mvn -ErrorAction SilentlyContinue
if ($mavenInstalado) { $mavenExecutavel = $mavenInstalado.Source }
elseif (Test-Path -LiteralPath $mavenLocal) { $mavenExecutavel = $mavenLocal }
else { throw 'Maven nao encontrado. Instale Maven e execute novamente.' }
& $mavenExecutavel '-Dmaven.repo.local=../../.tools/m2' '-Dstyle.color=never' '-l' 'execucao-junit.log' test
$resultadoMaven = $LASTEXITCODE
Get-Content -LiteralPath 'execucao-junit.log' -Encoding UTF8
Write-Host "Codigo de saida do Maven: $resultadoMaven"
exit $resultadoMaven
