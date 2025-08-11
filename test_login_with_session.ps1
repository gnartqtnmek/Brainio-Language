# Script Test Dang Nhap Voi Session Brainio
Write-Host "=== TEST DANG NHAP VOI SESSION BRAINIO ===" -ForegroundColor Green

# Test 1: Dang nhap voi user admin va kiem tra redirect
Write-Host "`n1. Test dang nhap voi user admin va kiem tra redirect..." -ForegroundColor Yellow
try {
    $session = New-Object Microsoft.PowerShell.Commands.WebRequestSession
    
    $loginData = @{
        username = "admin"
        password = "admin"
    }
    
    $response = Invoke-WebRequest -Uri "http://localhost:8080/login" -Method POST -Body $loginData -ContentType "application/x-www-form-urlencoded" -WebSession $session -ErrorAction Stop
    
    Write-Host "Status Code: $($response.StatusCode)" -ForegroundColor Cyan
    Write-Host "Response URL: $($response.BaseResponse.ResponseUri)" -ForegroundColor Cyan
    
    if ($response.StatusCode -eq 200) {
        Write-Host "OK Dang nhap admin thanh cong" -ForegroundColor Green
    } else {
        Write-Host "Loi dang nhap admin: Status $($response.StatusCode)" -ForegroundColor Red
    }
} catch {
    Write-Host "Loi dang nhap admin: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 2: Dang nhap voi user student va kiem tra redirect
Write-Host "`n2. Test dang nhap voi user student va kiem tra redirect..." -ForegroundColor Yellow
try {
    $session = New-Object Microsoft.PowerShell.Commands.WebRequestSession
    
    $loginData = @{
        username = "student"
        password = "password"
    }
    
    $response = Invoke-WebRequest -Uri "http://localhost:8080/login" -Method POST -Body $loginData -ContentType "application/x-www-form-urlencoded" -WebSession $session -ErrorAction Stop
    
    Write-Host "Status Code: $($response.StatusCode)" -ForegroundColor Cyan
    Write-Host "Response URL: $($response.BaseResponse.ResponseUri)" -ForegroundColor Cyan
    
    if ($response.StatusCode -eq 200) {
        Write-Host "OK Dang nhap student thanh cong" -ForegroundColor Green
    } else {
        Write-Host "Loi dang nhap student: Status $($response.StatusCode)" -ForegroundColor Red
    }
} catch {
    Write-Host "Loi dang nhap student: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 3: Kiem tra dashboard sau khi dang nhap
Write-Host "`n3. Kiem tra dashboard sau khi dang nhap..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/dashboard" -Method GET -WebSession $session -ErrorAction Stop
    
    Write-Host "Dashboard Status Code: $($response.StatusCode)" -ForegroundColor Cyan
    Write-Host "Dashboard URL: $($response.BaseResponse.ResponseUri)" -ForegroundColor Cyan
    
    if ($response.StatusCode -eq 200) {
        Write-Host "OK Truy cap dashboard thanh cong" -ForegroundColor Green
    } else {
        Write-Host "Loi truy cap dashboard: Status $($response.StatusCode)" -ForegroundColor Red
    }
} catch {
    Write-Host "Loi truy cap dashboard: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== HOAN THANH TEST DANG NHAP VOI SESSION ===" -ForegroundColor Green
