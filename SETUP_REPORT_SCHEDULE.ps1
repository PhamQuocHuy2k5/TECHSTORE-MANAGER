# Explicit user action only. Windows Task Scheduler, current logged-in user, daily 07:05.
# Requires Java 21, built jar, SQL Server reachable and enabled schedule in UI.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$runner = Join-Path $root 'RUN_REPORT_JOB.bat'
$jar = Join-Path $root 'target\techstore-manager-4.0.0-research.jar'
if (-not (Test-Path $jar)) { throw 'Chua build Maven. Chay BUILD_AND_TEST.bat truoc.' }
if (-not (Test-Path $runner)) { throw 'Khong tim thay RUN_REPORT_JOB.bat' }
$name = 'TechStoreManagerPeriodicReports'
$action = New-ScheduledTaskAction -Execute 'cmd.exe' -Argument ('/c "' + $runner + '"') -WorkingDirectory $root
$trigger = New-ScheduledTaskTrigger -Daily -At '07:05'
$settings = New-ScheduledTaskSettingsSet -StartWhenAvailable -AllowStartIfOnBatteries -DontStopIfGoingOnBatteries
$principal = New-ScheduledTaskPrincipal -UserId ([System.Security.Principal.WindowsIdentity]::GetCurrent().Name) -LogonType Interactive -RunLevel Limited
Register-ScheduledTask -TaskName $name -Action $action -Trigger $trigger -Settings $settings -Principal $principal -Force | Out-Null
Write-Host "Da dang ky $name luc 07:05, chi chay khi tai khoan dang dang nhap." -ForegroundColor Green
Write-Host 'Chi xuat khi da BAT trong giao dien TECHSTORE va SQL Server co the truy cap.'
Write-Host 'Go lich: Unregister-ScheduledTask -TaskName TechStoreManagerPeriodicReports -Confirm:$false'
