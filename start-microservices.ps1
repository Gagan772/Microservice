param(
    [switch]$DryRun
)

$ErrorActionPreference = "Stop"

$repoRoot = $PSScriptRoot
$mavenCmd = Get-Command mvn -ErrorAction SilentlyContinue
if (-not $mavenCmd) {
    throw "Maven ('mvn') was not found in PATH. Install Maven or add it to PATH, then rerun."
}

$shopArgs = @(
    "-NoExit",
    "-ExecutionPolicy", "Bypass",
    "-Command", "`$Host.UI.RawUI.WindowTitle='SHOP-MS (8081)'; mvn -pl shop-management-service spring-boot:run"
)

$productArgs = @(
    "-NoExit",
    "-ExecutionPolicy", "Bypass",
    "-Command", "`$Host.UI.RawUI.WindowTitle='PRODUCT-MS (8082)'; mvn -pl product-stock-service spring-boot:run"
)

if ($DryRun) {
    Write-Output "Repo: $repoRoot"
    Write-Output "Shop command: powershell $($shopArgs -join ' ')"
    Write-Output "Product command: powershell $($productArgs -join ' ')"
    exit 0
}

Start-Process -FilePath "powershell" -ArgumentList $shopArgs -WorkingDirectory $repoRoot
Start-Process -FilePath "powershell" -ArgumentList $productArgs -WorkingDirectory $repoRoot

Write-Output "Started SHOP-MS and PRODUCT-MS in separate terminal windows."
