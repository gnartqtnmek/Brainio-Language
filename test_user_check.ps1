# Script Kiem Tra User Trong Database
Write-Host "=== KIEM TRA USER TRONG DATABASE ===" -ForegroundColor Green

# Test 1: Kiem tra user admin
Write-Host "`n1. Kiem tra user admin..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/debug/user?username=admin" -Method GET -ErrorAction Stop
    Write-Host "OK User admin: $response" -ForegroundColor Green
} catch {
    Write-Host "Loi user admin: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 2: Kiem tra user test
Write-Host "`n2. Kiem tra user test..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/debug/user?username=test" -Method GET -ErrorAction Stop
    Write-Host "OK User test: $response" -ForegroundColor Green
} catch {
    Write-Host "Loi user test: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 3: Kiem tra user student
Write-Host "`n3. Kiem tra user student..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/debug/user?username=student" -Method GET -ErrorAction Stop
    Write-Host "OK User student: $response" -ForegroundColor Green
} catch {
    Write-Host "Loi user student: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 4: Kiem tra user john_doe
Write-Host "`n4. Kiem tra user john_doe..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/debug/user?username=john_doe" -Method GET -ErrorAction Stop
    Write-Host "OK User john_doe: $response" -ForegroundColor Green
} catch {
    Write-Host "Loi user john_doe: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 5: Kiem tra user jane_smith
Write-Host "`n5. Kiem tra user jane_smith..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/debug/user?username=jane_smith" -Method GET -ErrorAction Stop
    Write-Host "OK User jane_smith: $response" -ForegroundColor Green
} catch {
    Write-Host "Loi user jane_smith: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== HOAN THANH KIEM TRA USER ===" -ForegroundColor Green
Write-Host "Neu co user, hay thu dang nhap voi:" -ForegroundColor Cyan
Write-Host "1. Username: admin, Password: admin" -ForegroundColor Cyan
Write-Host "2. Username: student, Password: password" -ForegroundColor Cyan
Write-Host "3. Username: john_doe, Password: password" -ForegroundColor Cyan
Write-Host "4. Username: jane_smith, Password: password" -ForegroundColor Cyan
