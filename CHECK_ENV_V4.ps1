# Read-only workstation readiness check; no installation, SQL writes, or credentials.
$ErrorActionPreference = 'Continue'
Write-Host '===== TECHSTORE MANAGER V4 READINESS =====' -ForegroundColor Cyan
foreach ($tool in @('java','javac','mvn','python','ollama')) {
  $cmd = Get-Command $tool -ErrorAction SilentlyContinue
  if ($cmd) { Write-Host "[OK] $tool => $($cmd.Source)" -ForegroundColor Green }
  else { Write-Host "[MISSING] $tool" -ForegroundColor Yellow }
}
try { & java -version 2>&1 | Select-Object -First 2 } catch { Write-Host '[BLOCKED] Java not callable' }
try { & python --version 2>&1 } catch { Write-Host '[BLOCKED] Python not callable' }
try {
  $result = Test-NetConnection -ComputerName 127.0.0.1 -Port 1433 -WarningAction SilentlyContinue
  Write-Host "SQL TCP 1433 reachable: $($result.TcpTestSucceeded) (named instances may use another port)"
} catch { Write-Host '[BLOCKED] Unable to probe SQL port' }
try {
  $resp=Invoke-RestMethod -Uri 'http://127.0.0.1:11434/api/tags' -TimeoutSec 3
  $names=@($resp.models | ForEach-Object {$_.name})
  Write-Host "Ollama local models: $($names -join ', ')"
} catch { Write-Host '[INFO] Ollama is not running on localhost:11434' }
Write-Host 'Checks completed. No databases changed.' -ForegroundColor Cyan
