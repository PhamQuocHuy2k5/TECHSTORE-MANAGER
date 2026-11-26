param([switch]$Demo2026)
# TECHSTORE V5.3 — Always rebuild from CURRENT source (Windows PowerShell 5.1 compatible).
# Does not reset DB, overwrite config.properties, invent products, or execute a stale jar.
$ErrorActionPreference = 'Stop'
function Stop-Run([string]$message) { Write-Host "[STOP] $message" -ForegroundColor Red; exit 1 }
$source = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '..')).Path
$project = $source
$local = Join-Path $env:USERPROFILE 'TECHSTORE_MANAGER_V573_AUDIT_LOCAL'
Write-Host 'TECHSTORE MANAGER  /  V5.7.3 ANALYTICS  /  ENTERPRISE DEMO 2026' -ForegroundColor Cyan
if ($source -match '[^\u0000-\u007F]' -or $source -match '(?i)OneDrive') {
    New-Item -ItemType Directory -Force -Path $local | Out-Null
    Write-Host '[1/6] Dong bo MA NGUON MOI tu OneDrive sang duong dan khong dau...' -ForegroundColor Cyan
    & robocopy.exe $source $local /E /R:1 /W:1 /XD target .git .compile-check __pycache__ local-logs /XF config.properties '*.backup' '*.tmp' | Out-Null
    if($LASTEXITCODE -gt 7) { Stop-Run 'Khong dong bo duoc source sang thu muc local.' }
    # Explicit local config is never overwritten by sync.
    $project = $local
} else { Write-Host '[1/6] Chay tu source trong thu muc hien tai.' -ForegroundColor Green }
if(-not(Test-Path -LiteralPath (Join-Path $project 'pom.xml'))) { Stop-Run 'Thieu pom.xml.' }
$config=Join-Path $project 'config.properties'
if(-not(Test-Path -LiteralPath $config)) {
    $candidates=@((Join-Path $source 'config.properties'),
                  (Join-Path $env:USERPROFILE 'TECHSTORE_MANAGER_V57_ENTERPRISE_LOCAL\config.properties'),
                  (Join-Path $env:USERPROFILE 'TECHSTORE_MANAGER_V56_DEMO2026_LOCAL\config.properties'),
                  (Join-Path $env:USERPROFILE 'TECHSTORE_MANAGER_V55_BULK_IMPORT_LOCAL\config.properties'),
                  (Join-Path $env:USERPROFILE 'TECHSTORE_MANAGER_V54_WAREHOUSE_LOCAL\config.properties'),
                  (Join-Path $env:USERPROFILE 'TECHSTORE_MANAGER_V53_PREMIUM_LOCAL\config.properties'),
                  (Join-Path $env:USERPROFILE 'TECHSTORE_MANAGER_V52_PREMIUM_LOCAL\config.properties'),
                  (Join-Path $env:USERPROFILE 'TECHSTORE_MANAGER_V51_RC1_LOCAL\config.properties'),
                  (Join-Path $env:USERPROFILE 'TECHSTORE_MANAGER_V415\config.properties'))
    foreach($candidate in $candidates){
        if(Test-Path -LiteralPath $candidate){Copy-Item -LiteralPath $candidate -Destination $config;break}
    }
}
if(-not(Test-Path -LiteralPath $config)) {
    Copy-Item -LiteralPath (Join-Path $project 'config.example.properties') -Destination $config
    Write-Host '[CONFIG] Chua co cau hinh SQL cu, da tao config.properties tu MAU (khong co mat khau).' -ForegroundColor Yellow
    Write-Host '         Neu SQL khong o localhost\SQLEXPRESS, sua db.server va db.name trong config.properties.' -ForegroundColor Yellow
}
Write-Host '[2/6] Giu nguyen config va du lieu SQL (khong DROP, khong seed tu dong).' -ForegroundColor Green
$java=Get-Command java -ErrorAction SilentlyContinue
$mvn=Get-Command mvn.cmd -ErrorAction SilentlyContinue
if(-not $mvn){$mvn=Get-Command mvn -ErrorAction SilentlyContinue}
if(-not $java){Stop-Run 'Thieu Java 21 trong PATH'}
if(-not $mvn){Stop-Run 'Thieu Maven 3.9+ trong PATH'}
$version = (& cmd.exe /c "java -version 2>&1" | Out-String)
if($version -notmatch 'version "21\.' -and $version -notmatch 'openjdk version "21\.'){
    Stop-Run "Can Java 21 LTS. Java hien tai: $version"
}
$native=Join-Path $project 'native'
$authDll='mssql-jdbc_auth-12.8.1.x64.dll'
if(-not(Test-Path -LiteralPath (Join-Path $native $authDll))) {
    foreach($candidate in @((Join-Path $source "native\$authDll"),
                            (Join-Path $env:USERPROFILE "TECHSTORE_MANAGER_V57_ENTERPRISE_LOCAL\native\$authDll"),
                            (Join-Path $env:USERPROFILE "TECHSTORE_MANAGER_V56_DEMO2026_LOCAL\native\$authDll"),
                            (Join-Path $env:USERPROFILE "TECHSTORE_MANAGER_V55_BULK_IMPORT_LOCAL\native\$authDll"),
                            (Join-Path $env:USERPROFILE "TECHSTORE_MANAGER_V54_WAREHOUSE_LOCAL\native\$authDll"),
                            (Join-Path $env:USERPROFILE "TECHSTORE_MANAGER_V52_PREMIUM_LOCAL\native\$authDll"),
                            (Join-Path $env:USERPROFILE "TECHSTORE_MANAGER_V415\native\$authDll"))) {
        if(Test-Path -LiteralPath $candidate){
            New-Item -ItemType Directory -Force -Path $native | Out-Null
            Copy-Item -LiteralPath $candidate -Destination (Join-Path $native $authDll);break
        }
    }
}
if(-not(Test-Path -LiteralPath (Join-Path $native $authDll))) {
    Write-Host '[JDBC] Neu dung Windows Auth, can copy DLL CHINH THUC mssql-jdbc_auth-12.8.1.x64.dll vao native\.' -ForegroundColor Yellow
    Write-Host '       SQL Login khong can DLL. UI van co the xem catalog THAM KHAO offline.' -ForegroundColor Yellow
}
Set-Location -LiteralPath $project
Write-Host '[3/6] mvn clean package (bo tests; offline unit tests khong thay SQL integration)...' -ForegroundColor Cyan
& $mvn.Source clean package '-DskipTests'
if($LASTEXITCODE -ne 0){Stop-Run 'Build Maven that bai. Khong khoi dong lai jar V5.2 cu.'}
$jar=Join-Path $project 'target\techstore-manager-5.7.3-audit.jar'
if(-not(Test-Path -LiteralPath $jar)){Stop-Run "Khong tim thay JAR moi: $jar"}
$contents=& jar tf $jar
if($LASTEXITCODE -ne 0 -or !($contents -contains 'vn/techstore/Main.class') -or
   !($contents -contains 'vn/techstore/BundledCatalog.class') -or
   !($contents -contains 'vn/techstore/InventoryView.class') -or
   !($contents -contains 'vn/techstore/EntityBatchImport.class') -or
   !($contents -contains 'vn/techstore/Demo2026Seeder.class') -or
   !($contents -contains 'vn/techstore/Audit2026.class') -or
   !($contents -contains 'imports/MAU_DANH_MUC.xlsx') -or
   !($contents -contains 'catalog/SAN_PHAM_128_THAM_KHAO_DEMO.csv')) {
    Stop-Run 'JAR moi thieu class hoặc nguon 128 SKU. Khong khoi dong JAR cu.'
}
Write-Host '[4/6] SOURCE V5.7.3 da duoc dong goi kem 128 SKU DEMO minh bach.' -ForegroundColor Green
Write-Host '[5/6] Kiem tra ket noi SQL (chi doc, khong sua CSDL)...' -ForegroundColor Cyan
& java "-Djava.library.path=$native" -cp $jar vn.techstore.SqlConnectionProbe
if($LASTEXITCODE -ne 0){
   if($Demo2026){Stop-Run 'SQL chua san sang. Khong the tao DEMO.'}
   Write-Host '[SQL CHUA SAN SANG] Van mo giao dien voi thong bao loi SQL va catalog 128 SKU OFFLINE.' -ForegroundColor Yellow
   Write-Host '                 Kiem tra config.properties va Microsoft JDBC native DLL neu dung Windows Auth.' -ForegroundColor Yellow
}
Write-Host '[6/6] Khoi dong giao dien V5.7.3 PREMIUM.' -ForegroundColor Green
if($Demo2026){
    Write-Host "[DEMO] Tao/bo sung 12000 don va 3000 khach gia lap, khong reset DB. Session lock hotfix." -ForegroundColor Cyan
    & java "-Djava.library.path=$native" -cp $jar vn.techstore.Demo2026Seeder
    if($LASTEXITCODE -ne 0){Stop-Run "Tao DEMO that bai; xem loi SQL phia tren. Khong mo dashboard gia."}
    & java "-Djava.library.path=$native" -cp $jar vn.techstore.Audit2026
    if($LASTEXITCODE -ne 0){Stop-Run "Doi soat SQL that bai. Khong mo dashboard sai du lieu."}
    & java "-Djava.library.path=$native" -jar $jar --demo-2026
}else{ & java "-Djava.library.path=$native" -jar $jar }
if($LASTEXITCODE -ne 0){Stop-Run 'Java desktop app da thoat voi loi. Xem console o tren.'}
