# Script Test Don Gian
Write-Host "=== TEST KHOA HOC BRAINIO ===" -ForegroundColor Green

# Test trang chu
Write-Host "1. Test trang chu..." -ForegroundColor Cyan
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080" -Method GET
    Write-Host "✓ Trang chu: $($response.StatusCode)" -ForegroundColor Green
} catch {
    Write-Host "✗ Trang chu: $($_.Exception.Message)" -ForegroundColor Red
}

# Test trang khoa hoc
Write-Host "2. Test trang khoa hoc..." -ForegroundColor Cyan
try {
    $courses = Invoke-WebRequest -Uri "http://localhost:8080/courses" -Method GET
    Write-Host "✓ Trang khoa hoc: $($courses.StatusCode)" -ForegroundColor Green
    
    if ($courses.Content -match "English Basics") {
        Write-Host "✓ Tim thay khoa hoc English Basics" -ForegroundColor Green
    } else {
        Write-Host "⚠ Khong tim thay khoa hoc English Basics" -ForegroundColor Yellow
    }
} catch {
    Write-Host "✗ Trang khoa hoc: $($_.Exception.Message)" -ForegroundColor Red
}

# Test chi tiet khoa hoc
Write-Host "3. Test chi tiet khoa hoc..." -ForegroundColor Cyan
try {
    $courseDetail = Invoke-WebRequest -Uri "http://localhost:8080/courses/1" -Method GET
    Write-Host "✓ Chi tiet khoa hoc: $($courseDetail.StatusCode)" -ForegroundColor Green
} catch {
    Write-Host "✗ Chi tiet khoa hoc: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "Test hoan tat!" -ForegroundColor Green
