# Script Test Hien Thi Khoa Hoc Brainio
# Kiem tra viec hien thi khoa hoc va bai hoc

Write-Host "=== TEST HIEN THI KHOA HOC BRAINIO ===" -ForegroundColor Green
Write-Host "Kiem tra viec hien thi khoa hoc va bai hoc" -ForegroundColor Yellow
Write-Host ""

# Kiem tra ung dung co dang chay khong
Write-Host "1. Kiem tra ung dung Brainio..." -ForegroundColor Cyan
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080" -Method GET -TimeoutSec 10
    if ($response.StatusCode -eq 200) {
        Write-Host "✓ Ung dung Brainio dang chay" -ForegroundColor Green
    } else {
        Write-Host "⚠ Ung dung tra ve status code: $($response.StatusCode)" -ForegroundColor Yellow
    }
} catch {
    Write-Host "✗ Khong the ket noi den ung dung: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Hay dam bao ung dung Brainio dang chay tren port 8080" -ForegroundColor Yellow
    exit 1
}

# Kiem tra trang khoa hoc (khong can dang nhap)
Write-Host "`n2. Kiem tra trang khoa hoc (public access)..." -ForegroundColor Cyan
try {
    $coursesResponse = Invoke-WebRequest -Uri "http://localhost:8080/courses" -Method GET -TimeoutSec 10
    
    if ($coursesResponse.StatusCode -eq 200) {
        Write-Host "✓ Trang khoa hoc truy cap thanh cong" -ForegroundColor Green
        
        # Kiem tra noi dung
        if ($coursesResponse.Content -match "Khoa hoc Dragon") {
            Write-Host "✓ Hien thi tieu de 'Khoa hoc Dragon'" -ForegroundColor Green
        } else {
            Write-Host "⚠ Khong tim thay tieu de 'Khoa hoc Dragon'" -ForegroundColor Yellow
        }
        
        if ($coursesResponse.Content -match "English Basics") {
            Write-Host "✓ Tim thay khoa hoc 'English Basics'" -ForegroundColor Green
        } else {
            Write-Host "⚠ Khong tim thay khoa hoc 'English Basics'" -ForegroundColor Yellow
        }
        
        if ($coursesResponse.Content -match "Hoc cung Dragon") {
            Write-Host "✓ Tim thay nut 'Hoc cung Dragon'" -ForegroundColor Green
        } else {
            Write-Host "⚠ Khong tim thay nut 'Hoc cung Dragon'" -ForegroundColor Yellow
        }
        
        # Kiem tra co bao nhieu khoa hoc
        $courseCount = ([regex]::Matches($coursesResponse.Content, "card-title")).Count
        Write-Host "✓ Tim thay $courseCount khoa hoc" -ForegroundColor Green
        
    } else {
        Write-Host "⚠ Trang khoa hoc tra ve status code: $($coursesResponse.StatusCode)" -ForegroundColor Yellow
    }
    
} catch {
    Write-Host "✗ Loi khi truy cap trang khoa hoc: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode
        Write-Host "Status code: $statusCode" -ForegroundColor Yellow
        
        if ($statusCode -eq 403) {
            Write-Host "Loi 403 Forbidden - Van con van de voi cau hinh bao mat" -ForegroundColor Red
        } elseif ($statusCode -eq 500) {
            Write-Host "Loi 500 Internal Server Error - Co van de voi server" -ForegroundColor Red
        }
    }
}

# Kiem tra chi tiet khoa hoc dau tien
Write-Host "`n3. Kiem tra chi tiet khoa hoc..." -ForegroundColor Cyan
try {
    $courseDetailResponse = Invoke-WebRequest -Uri "http://localhost:8080/courses/1" -Method GET -TimeoutSec 10
    
    if ($courseDetailResponse.StatusCode -eq 200) {
        Write-Host "✓ Trang chi tiet khoa hoc truy cap thanh cong" -ForegroundColor Green
        
        # Kiem tra noi dung
        if ($courseDetailResponse.Content -match "Bat dau hoc cung Brainio Dragon") {
            Write-Host "✓ Tim thay nut 'Bat dau hoc cung Brainio Dragon'" -ForegroundColor Green
        } else {
            Write-Host "⚠ Khong tim thay nut 'Bat dau hoc cung Brainio Dragon'" -ForegroundColor Yellow
        }
        
        if ($courseDetailResponse.Content -match "Danh sach bai hoc") {
            Write-Host "✓ Tim thay phan 'Danh sach bai hoc'" -ForegroundColor Green
        } else {
            Write-Host "⚠ Khong tim thay phan 'Danh sach bai hoc'" -ForegroundColor Yellow
        }
        
        # Kiem tra co bao nhieu bai hoc
        $lessonCount = ([regex]::Matches($courseDetailResponse.Content, "list-group-item")).Count
        Write-Host "✓ Tim thay $lessonCount bai hoc" -ForegroundColor Green
        
    } else {
        Write-Host "⚠ Trang chi tiet khoa hoc tra ve status code: $($courseDetailResponse.StatusCode)" -ForegroundColor Yellow
    }
    
} catch {
    Write-Host "✗ Loi khi truy cap chi tiet khoa hoc: $($_.Exception.Message)" -ForegroundColor Red
}

# Kiem tra bai hoc dau tien
Write-Host "`n4. Kiem tra bai hoc dau tien..." -ForegroundColor Cyan
try {
    $lessonResponse = Invoke-WebRequest -Uri "http://localhost:8080/courses/1/lessons/1" -Method GET -TimeoutSec 10
    
    if ($lessonResponse.StatusCode -eq 200) {
        Write-Host "✓ Trang bai hoc truy cap thanh cong" -ForegroundColor Green
        
        # Kiem tra noi dung
        if ($lessonResponse.Content -match "Noi dung bai hoc") {
            Write-Host "✓ Tim thay phan 'Noi dung bai hoc'" -ForegroundColor Green
        } else {
            Write-Host "⚠ Khong tim thay phan 'Noi dung bai hoc'" -ForegroundColor Yellow
        }
        
        if ($lessonResponse.Content -match "Bai tap") {
            Write-Host "✓ Tim thay phan 'Bai tap'" -ForegroundColor Green
        } else {
            Write-Host "⚠ Khong tim thay phan 'Bai tap'" -ForegroundColor Yellow
        }
        
        if ($lessonResponse.Content -match "Hoan thanh bai hoc cung Dragon") {
            Write-Host "✓ Tim thay nut 'Hoan thanh bai hoc cung Dragon'" -ForegroundColor Green
        } else {
            Write-Host "⚠ Khong tim thay nut 'Hoan thanh bai hoc cung Dragon'" -ForegroundColor Yellow
        }
        
    } else {
        Write-Host "⚠ Trang bai hoc tra ve status code: $($lessonResponse.StatusCode)" -ForegroundColor Yellow
    }
    
} catch {
    Write-Host "✗ Loi khi truy cap bai hoc: $($_.Exception.Message)" -ForegroundColor Red
}

# Kiem tra dashboard (can dang nhap)
Write-Host "`n5. Kiem tra dashboard (can dang nhap)..." -ForegroundColor Cyan
try {
    $dashboardResponse = Invoke-WebRequest -Uri "http://localhost:8080/dashboard" -Method GET -TimeoutSec 10
    
    if ($dashboardResponse.StatusCode -eq 200) {
        Write-Host "⚠ Dashboard truy cap duoc ma khong can dang nhap (co van de bao mat)" -ForegroundColor Yellow
    } else {
        Write-Host "✓ Dashboard yeu cau dang nhap (bao mat hoat dong)" -ForegroundColor Green
    }
    
} catch {
    if ($_.Exception.Response -and $_.Exception.Response.StatusCode -eq 302) {
        Write-Host "✓ Dashboard chuyen huong den trang dang nhap (bao mat hoat dong)" -ForegroundColor Green
    } else {
        Write-Host "⚠ Dashboard co van de: $($_.Exception.Message)" -ForegroundColor Yellow
    }
}

Write-Host "`n=== KET QUA TEST ===" -ForegroundColor Green
Write-Host "Neu cac trang khoa hoc va bai hoc hien thi duoc, van de da duoc khac phuc." -ForegroundColor Yellow
Write-Host "Neu van co loi, hay kiem tra:" -ForegroundColor Cyan
Write-Host "1. Cau hinh bao mat da duoc cap nhat chua" -ForegroundColor White
Write-Host "2. Ung dung da duoc khoi dong lai chua" -ForegroundColor White
Write-Host "3. Database co du lieu khoa hoc va bai hoc khong" -ForegroundColor White
Write-Host "4. Log ung dung co loi gi khong" -ForegroundColor White
Write-Host ""
Write-Host "Test hoan tat!" -ForegroundColor Green
