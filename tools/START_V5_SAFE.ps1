# No SQL migration/reset and no production credential writes. Does not alter source V4.1.5.
$ErrorActionPreference = 'Stop'
$source = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '..')).Path
$old = Join-Path $env:USERPROFILE 'TECHSTORE_MANAGER_V415'
$local = Join-Path $env:USERPROFILE 'TECHSTORE_MANAGER_V51_RC1_LOCAL'

function Stop-With($message) {
    Write-Host ('[STOP] ' + $message) -ForegroundColor Red
    exit 1
}
Write-Host '[TECHSTORE V5.1 RC1] Safe production candidate startup' -ForegroundColor Cyan

# Maven on some Windows PCs fails to handle Unicode/OneDrive folders (native DLL copying).
# Copy to a predictable local ASCII path on the first run, never overwrite an existing installation.
$project = $source
if ($source -match '[^\u0000-\u007F]' -or $source -match '(?i)OneDrive') {
    if (!(Test-Path -LiteralPath (Join-Path $local 'pom.xml'))) {
        if (Test-Path -LiteralPath $local) {
            Stop-With ('Target folder already exists, refuse to overwrite: ' + $local)
        }
        Write-Host ('[1/6] Copying new code to short local path: ' + $local) -ForegroundColor Yellow
        New-Item -ItemType Directory -Path $local -Force | Out-Null
        & robocopy.exe $source $local /E /R:1 /W:1 /XD target .git .compile-check __pycache__ /XF config.properties *.backup *.tmp | Out-Null
        if ($LASTEXITCODE -gt 7) { Stop-With 'Robocopy failed; no database was changed.' }
    } else {
        Write-Host '[1/6] Using existing local working folder (no overwrite)' -ForegroundColor Cyan
    }
    $project = $local
} else {
    Write-Host '[1/6] Source path is suitable for Maven' -ForegroundColor Green
}
if (!(Test-Path -LiteralPath (Join-Path $project 'pom.xml'))) { Stop-With 'pom.xml is missing' }

$config = Join-Path $project 'config.properties'
$oldConfig = Join-Path $old 'config.properties'
if (!(Test-Path -LiteralPath $config)) {
    if (!(Test-Path -LiteralPath $oldConfig)) { Stop-With 'Missing working config.properties from V4.1.5. Refusing to guess SQL address.' }
    Copy-Item -LiteralPath $oldConfig -Destination $config
    Write-Host '[2/6] Copied verified V4.1.5 SQL configuration' -ForegroundColor Green
} else { Write-Host '[2/6] Preserved existing V5 SQL configuration' -ForegroundColor Green }

$native = Join-Path $project 'native'
$expected = 'mssql-jdbc_auth-12.8.1.x64.dll'
$auth = Join-Path $native $expected
if (!(Test-Path -LiteralPath $auth)) {
    $oldAuth = Join-Path (Join-Path $old 'native') $expected
    if (!(Test-Path -LiteralPath $oldAuth)) { Stop-With ('Missing official auth DLL in V4.1.5: ' + $expected) }
    New-Item -ItemType Directory -Path $native -Force | Out-Null
    Copy-Item -LiteralPath $oldAuth -Destination $auth
}
Write-Host '[3/6] JDBC Windows auth DLL present (12.8.1 x64)' -ForegroundColor Green

$mvn = Get-Command 'mvn.cmd' -ErrorAction SilentlyContinue
if ($null -eq $mvn) { $mvn = Get-Command 'mvn' -ErrorAction SilentlyContinue }
if ($null -eq $mvn) { Stop-With 'Apache Maven missing from PATH' }
if ($null -eq (Get-Command 'java' -ErrorAction SilentlyContinue)) { Stop-With 'Java 21 missing from PATH' }
Set-Location -LiteralPath $project
Write-Host '[4/6] Clean build using the actual V5 pom.xml' -ForegroundColor Yellow
& $mvn.Source clean package '-DskipTests'
if ($LASTEXITCODE -ne 0) { Stop-With 'Maven failed; inspect the [ERROR] lines above' }
$jar = Join-Path $project 'target\techstore-manager-5.1.0-rc1.jar'
if (!(Test-Path -LiteralPath $jar)) { Stop-With ('Exact versioned JAR missing: ' + $jar) }
$classes = & jar tf $jar
if ($LASTEXITCODE -ne 0 -or
    !($classes -contains 'vn/techstore/SqlConnectionProbe.class') -or
    !($classes -contains 'vn/techstore/Main.class')) {
    Stop-With 'New JAR missing required classes. Refusing to run a stale build.'
}
Write-Host '[5/6] Checking SQL access without modifying data' -ForegroundColor Yellow
& java "-Djava.library.path=$native" -cp $jar vn.techstore.SqlConnectionProbe
if ($LASTEXITCODE -ne 0) { Stop-With 'JDBC read-only probe failed. Do NOT run SQL setup/reset.' }
Write-Host '[6/6] Opening TECHSTORE MANAGER V5.1 review build...' -ForegroundColor Green
& java "-Djava.library.path=$native" -jar $jar
if ($LASTEXITCODE -ne 0) { Stop-With 'Java application ended with error' }
