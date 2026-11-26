# Historical compatibility entrypoint; always run current V5.4 source launcher.
& (Join-Path $PSScriptRoot 'START_V54_WAREHOUSE.ps1')
exit $LASTEXITCODE
