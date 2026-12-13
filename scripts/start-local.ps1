$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

Write-Host "Building executable JARs for Eureka + 5 microservices..."
.\mvnw.cmd -B package -DskipTests
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "Starting eureka-server (8761)..."
Start-Process java -ArgumentList "-jar", "eureka-server\target\eureka-server-1.0.0.jar"

for ($i = 0; $i -lt 30; $i++) {
    try {
        $h = Invoke-RestMethod "http://localhost:8761/actuator/health" -TimeoutSec 2
        if ($h.status -eq "UP") { break }
    } catch {}
    Start-Sleep -Seconds 1
}

$services = @(
    "inventory-service",
    "order-service",
    "payment-service",
    "notification-service",
    "delivery-service"
)

foreach ($svc in $services) {
    Write-Host "Starting $svc..."
    Start-Process java -ArgumentList "-jar", "$svc\target\$svc-1.0.0.jar"
}

Write-Host "All 6 Spring Boot processes launched! Open http://localhost:8761 after ~20 seconds."
