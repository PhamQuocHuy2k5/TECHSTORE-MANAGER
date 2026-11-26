# TECHSTORE Manager V5.2 Premium UI — safe Java 21 launcher.
# Never resets/migrates SQL, never overwrites config.properties and never executes a stale JAR.
$ErrorActionPreference='Stop'
function Halt([string]$message) { Write-Host "[STOP] $message" -ForegroundColor Red; exit 1 }
$source=(Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '..')).Path
$old=Join-Path $env:USERPROFILE 'TECHSTORE_MANAGER_V415'
$local=Join-Path $env:USERPROFILE 'TECHSTORE_MANAGER_V52_PREMIUM_LOCAL'
Write-Host '=== TECHSTORE V5.2 / PREMIUM VISUAL EDITION ===' -ForegroundColor Cyan
$project=$source
if($source -match '[^\u0000-\u007F]' -or $source -match '(?i)OneDrive') {
    if(-not (Test-Path -LiteralPath $local)) { New-Item -ItemType Directory -Path $local -Force | Out-Null }
    # Critical fix: synchronize every run so old copied V5.1 source is never silently reused.
    Write-Host '[1/6] Synchronizing fresh source code to ASCII local path' -ForegroundColor Cyan
    & robocopy.exe $source $local /E /R:1 /W:1 /XD target .git .compile-check __pycache__ local-logs /XF config.properties '*.backup' '*.tmp' | Out-Null
    if($LASTEXITCODE -gt 7) { Halt 'Failed to synchronize source code from OneDrive.' }
    $project=$local
} else { Write-Host '[1/6] Running local source in place' -ForegroundColor Green }
if(-not(Test-Path -LiteralPath (Join-Path $project 'pom.xml'))) { Halt 'pom.xml not found.' }
$config=Join-Path $project 'config.properties'; $oldConfig=Join-Path $old 'config.properties'
if(-not(Test-Path -LiteralPath $config)) {
    if(-not(Test-Path -LiteralPath $oldConfig)) { Halt 'No verified V4.1.5 SQL configuration; refusing to guess.' }
    Copy-Item -LiteralPath $oldConfig -Destination $config
}
Write-Host '[2/6] Preserving SQL Server configuration' -ForegroundColor Green
$native=Join-Path $project 'native';$auth='mssql-jdbc_auth-12.8.1.x64.dll'
if(-not(Test-Path -LiteralPath (Join-Path $native $auth))) {
    $verified=Join-Path (Join-Path $old 'native') $auth
    if(-not(Test-Path -LiteralPath $verified)) { Halt 'Missing official Microsoft SQL integrated-auth DLL.' }
    New-Item -ItemType Directory -Path $native -Force | Out-Null
    Copy-Item -LiteralPath $verified -Destination (Join-Path $native $auth)
}
Write-Host '[3/6] Matching Windows JDBC auth DLL present' -ForegroundColor Green
# Bring forward any real local product photos without overwriting new files or falsifying approval.
$photoDest=Join-Path $project 'assets\products';New-Item -ItemType Directory -Path $photoDest -Force | Out-Null
$previousPhotoRoots=@((Join-Path $old 'assets\products'),(Join-Path $env:USERPROFILE 'TECHSTORE_MANAGER_V51_RC1_LOCAL\assets\products'))
foreach($origin in $previousPhotoRoots){
    if(Test-Path -LiteralPath $origin){
        Get-ChildItem -LiteralPath $origin -File -ErrorAction SilentlyContinue | Where-Object {
            $_.Name -match '^[A-Za-z0-9_-]{1,30}(?:_[2-9])?\.(jpg|jpeg|png)(\.origin\.txt)?$'
        } | ForEach-Object {
            $destination=Join-Path $photoDest $_.Name
            if(-not(Test-Path -LiteralPath $destination)) { Copy-Item -LiteralPath $_.FullName -Destination $destination }
        }
    }
}
$java=Get-Command java -ErrorAction SilentlyContinue
$mvn=Get-Command mvn.cmd -ErrorAction SilentlyContinue
if(-not $mvn){$mvn=Get-Command mvn -ErrorAction SilentlyContinue}
if(-not $java){Halt 'Java 21 is missing from PATH'}
if(-not $mvn){Halt 'Maven is missing from PATH'}
Set-Location -LiteralPath $project
Write-Host '[4/6] Rebuilding the EXACT V5.2 premium interface JAR' -ForegroundColor Cyan
& $mvn.Source clean package '-DskipTests'
if($LASTEXITCODE -ne 0){Halt 'Maven failed; copy the [ERROR] output.'}
$jar=Join-Path $project 'target\techstore-manager-5.2.0-premium-ui.jar'
if(-not(Test-Path -LiteralPath $jar)){Halt "New JAR not found: $jar"}
$classes=& jar tf $jar
if($LASTEXITCODE -ne 0 -or !($classes -contains 'vn/techstore/Main.class') -or !($classes -contains 'vn/techstore/PremiumUI.class') -or !($classes -contains 'vn/techstore/SqlConnectionProbe.class')){
    Halt 'New Premium UI classes missing from JAR; refusing to run stale code.'
}
Write-Host '[5/6] Checking SQL Server (read-only probe)' -ForegroundColor Cyan
& java "-Djava.library.path=$native" -cp $jar vn.techstore.SqlConnectionProbe
if($LASTEXITCODE -ne 0){Halt 'JDBC read-only connection probe failed. Do not reset SQL.'}
Write-Host '[6/6] OPENING PREMIUM UI V5.2 — PRODUCT STUDIO + ROUNDED DESIGN' -ForegroundColor Green
& java "-Djava.library.path=$native" -jar $jar
if($LASTEXITCODE -ne 0){Halt 'Java application ended with error.'}
