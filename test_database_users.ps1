# Script Test Database Users Brainio
Write-Host "=== TEST DATABASE USERS BRAINIO ===" -ForegroundColor Green

# Test 1: Kiem tra endpoint debug users
Write-Host "`n1. Kiem tra endpoint debug users..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/debug/users" -Method GET -ErrorAction Stop
    Write-Host "OK Debug users: $response" -ForegroundColor Green
} catch {
    Write-Host "Loi debug users: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 2: Kiem tra endpoint check user
Write-Host "`n2. Kiem tra endpoint check user..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/check-user?username=admin" -Method GET -ErrorAction Stop
    Write-Host "OK Check user admin: $response" -ForegroundColor Green
} catch {
    Write-Host "Loi check user admin: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 3: Kiem tra endpoint check user student
Write-Host "`n3. Kiem tra endpoint check user student..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/check-user?username=student" -Method GET -ErrorAction Stop
    Write-Host "OK Check user student: $response" -ForegroundColor Green
} catch {
    Write-Host "Loi check user student: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 4: Kiem tra endpoint health
Write-Host "`n4. Kiem tra endpoint health..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/actuator/health" -Method GET -ErrorAction Stop
    Write-Host "OK Health check: $response" -ForegroundColor Green
} catch {
    Write-Host "Loi health check: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 5: Kiem tra endpoint info
Write-Host "`n5. Kiem tra endpoint info..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/actuator/info" -Method GET -ErrorAction Stop
    Write-Host "OK Info: $response" -ForegroundColor Green
} catch {
    Write-Host "Loi info: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== HOAN THANH TEST DATABASE USERS ===" -ForegroundColor Green
