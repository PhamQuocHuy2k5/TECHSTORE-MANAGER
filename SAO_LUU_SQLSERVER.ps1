# TECHSTORE MANAGER - Manual, non-destructive, COPY_ONLY database backup.
# Run on Windows with SQL Server access and BACKUP DATABASE permission.
# This script never restores, deletes tables, or overwrites an existing .bak file.
[CmdletBinding()]
param(
    [string]$Server = '.\SQLEXPRESS',
    [string]$Database = 'TechStoreManagerDemo',
    [string]$BackupFolder = 'C:\TechStoreBackups'
)
$ErrorActionPreference = 'Stop'
if ($Database -notmatch '^[A-Za-z0-9_]{1,128}$') { throw 'Tên cơ sở dữ liệu không hợp lệ.' }
if (-not (Test-Path -LiteralPath $BackupFolder -PathType Container)) {
    New-Item -ItemType Directory -Path $BackupFolder -Force | Out-Null
}
$stamp = Get-Date -Format 'yyyyMMdd_HHmmss_fff'
$file = Join-Path $BackupFolder ("{0}_COPYONLY_{1}.bak" -f $Database, $stamp)
if (Test-Path -LiteralPath $file) { throw 'File sao lưu đã tồn tại; không ghi đè.' }
Write-Host "Database: $Database" -ForegroundColor Cyan
Write-Host "Server: $Server"
Write-Host "Nơi ghi bản sao lưu: $file"
Write-Warning 'Đường dẫn phải truy cập được bởi tài khoản dịch vụ SQL Server. Không chạy lệnh này trên CSDL chưa được phép.'
$answer = Read-Host 'Nhập SAO LUU để xác nhận'
if ($answer -cne 'SAO LUU') { Write-Host 'Đã hủy, không thay đổi dữ liệu.'; exit 0 }
Add-Type -AssemblyName System.Data
$builder = New-Object System.Data.SqlClient.SqlConnectionStringBuilder
$builder.DataSource = $Server
$builder.InitialCatalog = 'master'
$builder.IntegratedSecurity = $true
$builder.Encrypt = $true
$builder.TrustServerCertificate = $true
$builder.ConnectTimeout = 10
$connection = New-Object System.Data.SqlClient.SqlConnection($builder.ConnectionString)
try {
    $connection.Open()
    $cmd = $connection.CreateCommand()
    $cmd.CommandTimeout = 600
    $cmd.CommandText = "BACKUP DATABASE [$Database] TO DISK = @destination WITH COPY_ONLY, CHECKSUM, STATS = 10"
    [void]$cmd.Parameters.Add('@destination',[System.Data.SqlDbType]::NVarChar,4000)
    $cmd.Parameters['@destination'].Value = $file
    [void]$cmd.ExecuteNonQuery()
    $verify = $connection.CreateCommand()
    $verify.CommandTimeout = 600
    $verify.CommandText = 'RESTORE VERIFYONLY FROM DISK = @source WITH CHECKSUM'
    [void]$verify.Parameters.Add('@source',[System.Data.SqlDbType]::NVarChar,4000)
    $verify.Parameters['@source'].Value = $file
    [void]$verify.ExecuteNonQuery()
    Write-Host "SAO LƯU THÀNH CÔNG + VERIFYONLY: $file" -ForegroundColor Green
} catch {
    Write-Error ('Sao lưu thất bại. Kiểm tra quyền BACKUP DATABASE, quyền ghi file của dịch vụ SQL Server, và đường dẫn. ' + $_.Exception.Message)
    exit 1
} finally {
    if ($connection) { $connection.Dispose() }
}
