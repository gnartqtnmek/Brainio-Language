# Script Test Dang Nhap Thuc Te Brainio
Write-Host "=== TEST DANG NHAP THUC TE BRAINIO ===" -ForegroundColor Green

# Test 1: Dang nhap voi user admin
Write-Host "`n1. Test dang nhap voi user admin..." -ForegroundColor Yellow
try {
    $loginData = @{
        username = "admin"
        password = "admin"
    }
    
    $response = Invoke-RestMethod -Uri "http://localhost:8080/login" -Method POST -Body $loginData -ContentType "application/x-www-form-urlencoded" -ErrorAction Stop
    Write-Host "OK Dang nhap admin: $response" -ForegroundColor Green
} catch {
    Write-Host "Loi dang nhap admin: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 2: Dang nhap voi user student
Write-Host "`n2. Test dang nhap voi user student..." -ForegroundColor Yellow
try {
    $loginData = @{
        username = "student"
        password = "password"
    }
    
    $response = Invoke-RestMethod -Uri "http://localhost:8080/login" -Method POST -Body $loginData -ContentType "application/x-www-form-urlencoded" -ErrorAction Stop
    Write-Host "OK Dang nhap student: $response" -ForegroundColor Green
} catch {
    Write-Host "Loi dang nhap student: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 3: Dang nhap voi user john_doe
Write-Host "`n3. Test dang nhap voi user john_doe..." -ForegroundColor Yellow
try {
    $loginData = @{
        username = "john_doe"
        password = "password"
    }
    
    $response = Invoke-RestMethod -Uri "http://localhost:8080/login" -Method POST -Body $loginData -ContentType "application/x-www-form-urlencoded" -ErrorAction Stop
    Write-Host "OK Dang nhap john_doe: $response" -ForegroundColor Green
} catch {
    Write-Host "Loi dang nhap john_doe: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 4: Dang nhap voi user jane_smith
Write-Host "`n4. Test dang nhap voi user jane_smith..." -ForegroundColor Yellow
try {
    $loginData = @{
        username = "jane_smith"
        password = "password"
    }
    
    $response = Invoke-RestMethod -Uri "http://localhost:8080/login" -Method POST -Body $loginData -ContentType "application/x-www-form-urlencoded" -ErrorAction Stop
    Write-Host "OK Dang nhap jane_smith: $response" -ForegroundColor Green
} catch {
    Write-Host "Loi dang nhap jane_smith: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== HOAN THANH TEST DANG NHAP ===" -ForegroundColor Green
