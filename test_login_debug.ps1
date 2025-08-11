# Script Debug Dang Nhap Brainio
Write-Host "=== DEBUG DANG NHAP BRAINIO ===" -ForegroundColor Green

# Test 1: Kiem tra ket noi database
Write-Host "`n1. Kiem tra ket noi database..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/check-user?username=test" -Method GET -ErrorAction Stop
    Write-Host "OK Ket noi database: $response" -ForegroundColor Green
} catch {
    Write-Host "Loi ket noi database: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 2: Kiem tra endpoint dang nhap
Write-Host "`n2. Kiem tra endpoint dang nhap..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/login" -Method GET -ErrorAction Stop
    Write-Host "OK Endpoint dang nhap" -ForegroundColor Green
} catch {
    Write-Host "Loi endpoint dang nhap: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 3: Kiem tra dashboard
Write-Host "`n3. Kiem tra dashboard..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/dashboard" -Method GET -ErrorAction Stop
    Write-Host "OK Dashboard" -ForegroundColor Green
} catch {
    if ($_.Exception.Response.StatusCode -eq 302) {
        Write-Host "OK Dashboard redirect (binh thuong khi chua dang nhap)" -ForegroundColor Green
    } else {
        Write-Host "Loi dashboard: $($_.Exception.Message)" -ForegroundColor Red
    }
}

# Test 4: Kiem tra logs ung dung
Write-Host "`n4. Kiem tra logs ung dung..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/debug/user?username=admin" -Method GET -ErrorAction Stop
    Write-Host "OK Debug endpoint: $response" -ForegroundColor Green
} catch {
    Write-Host "Loi debug endpoint: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 5: Kiem tra cau hinh OAuth2
Write-Host "`n5. Kiem tra cau hinh OAuth2..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/oauth2/authorization/google" -Method GET -ErrorAction Stop
    Write-Host "OK OAuth2 Google" -ForegroundColor Green
} catch {
    if ($_.Exception.Response.StatusCode -eq 302) {
        Write-Host "OK OAuth2 Google redirect (binh thuong)" -ForegroundColor Green
    } else {
        Write-Host "Loi OAuth2 Google: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "`n=== HOAN THANH DEBUG ===" -ForegroundColor Green
Write-Host "Neu co loi, hay kiem tra:" -ForegroundColor Cyan
Write-Host "1. Database connection" -ForegroundColor Cyan
Write-Host "2. Spring Boot logs" -ForegroundColor Cyan
Write-Host "3. Entity relationships" -ForegroundColor Cyan
Write-Host "4. Repository methods" -ForegroundColor Cyan
