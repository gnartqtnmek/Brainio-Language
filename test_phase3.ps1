# Script Test Đăng Nhập Brainio Phase 3
# Kiểm tra đăng nhập với vai trò "Người học"

Write-Host "=== TEST ĐĂNG NHẬP BRAINIO PHASE 3 ===" -ForegroundColor Green
Write-Host "Kiểm tra đăng nhập với vai trò 'Người học'" -ForegroundColor Yellow
Write-Host ""

# Kiểm tra kết nối database
Write-Host "1. Kiểm tra kết nối database..." -ForegroundColor Cyan
try {
    $connection = New-Object System.Data.SqlClient.SqlConnection
    $connection.ConnectionString = "Server=localhost,1433;Database=brainio;User Id=sa;Password=Ntqtrang@3110;Encrypt=true;TrustServerCertificate=true"
    $connection.Open()
    Write-Host "✓ Kết nối database thành công" -ForegroundColor Green
    $connection.Close()
} catch {
    Write-Host "✗ Lỗi kết nối database: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Kiểm tra ứng dụng có đang chạy không
Write-Host "`n2. Kiểm tra ứng dụng Brainio..." -ForegroundColor Cyan
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080" -Method GET -TimeoutSec 10
    if ($response.StatusCode -eq 200) {
        Write-Host "✓ Ứng dụng Brainio đang chạy" -ForegroundColor Green
    } else {
        Write-Host "⚠ Ứng dụng trả về status code: $($response.StatusCode)" -ForegroundColor Yellow
    }
} catch {
    Write-Host "✗ Không thể kết nối đến ứng dụng: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "Hãy đảm bảo ứng dụng Brainio đang chạy trên port 8080" -ForegroundColor Yellow
    exit 1
}

# Kiểm tra trang đăng nhập
Write-Host "`n3. Kiểm tra trang đăng nhập..." -ForegroundColor Cyan
try {
    $loginResponse = Invoke-WebRequest -Uri "http://localhost:8080/login" -Method GET -TimeoutSec 10
    if ($loginResponse.StatusCode -eq 200) {
        Write-Host "✓ Trang đăng nhập hoạt động bình thường" -ForegroundColor Green
    } else {
        Write-Host "⚠ Trang đăng nhập trả về status code: $($loginResponse.StatusCode)" -ForegroundColor Yellow
    }
} catch {
    Write-Host "✗ Lỗi khi truy cập trang đăng nhập: $($_.Exception.Message)" -ForegroundColor Red
}

# Kiểm tra đăng nhập với tài khoản test
Write-Host "`n4. Kiểm tra đăng nhập với tài khoản test..." -ForegroundColor Cyan

# Tạo session để duy trì đăng nhập
$session = New-Object Microsoft.PowerShell.Commands.WebRequestSession

try {
    # Lấy CSRF token từ trang đăng nhập
    $loginPage = Invoke-WebRequest -Uri "http://localhost:8080/login" -Method GET -WebSession $session
    $csrfToken = ""
    
    # Tìm CSRF token trong HTML (nếu có)
    if ($loginPage.Content -match 'name="_csrf" value="([^"]+)"') {
        $csrfToken = $matches[1]
        Write-Host "✓ Tìm thấy CSRF token" -ForegroundColor Green
    } else {
        Write-Host "⚠ Không tìm thấy CSRF token, tiếp tục không có token" -ForegroundColor Yellow
    }
    
    # Chuẩn bị dữ liệu đăng nhập
    $loginData = @{
        username = "teststudent"
        password = "password123"
    }
    
    # Thêm CSRF token nếu có
    if ($csrfToken) {
        $loginData["_csrf"] = $csrfToken
    }
    
    Write-Host "Thử đăng nhập với username: teststudent" -ForegroundColor Yellow
    
    # Thực hiện đăng nhập
    $loginResponse = Invoke-WebRequest -Uri "http://localhost:8080/login" -Method POST -WebSession $session -Body $loginData -TimeoutSec 15
    
    Write-Host "✓ Đăng nhập thành công, status code: $($loginResponse.StatusCode)" -ForegroundColor Green
    
    # Kiểm tra chuyển hướng
    if ($loginResponse.BaseResponse.ResponseUri -and $loginResponse.BaseResponse.ResponseUri.AbsolutePath -eq "/dashboard") {
        Write-Host "✓ Chuyển hướng đến dashboard thành công" -ForegroundColor Green
    } else {
        Write-Host "⚠ Chuyển hướng không như mong đợi" -ForegroundColor Yellow
    }
    
} catch {
    Write-Host "✗ Lỗi khi đăng nhập: $($_.Exception.Message)" -ForegroundColor Red
    
    # Kiểm tra response để hiểu lỗi
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode
        Write-Host "Status code: $statusCode" -ForegroundColor Yellow
        
        if ($statusCode -eq 500) {
            Write-Host "Lỗi 500 Internal Server Error - Có vấn đề với server" -ForegroundColor Red
            Write-Host "Kiểm tra log của ứng dụng để tìm nguyên nhân" -ForegroundColor Yellow
        }
    }
}

# Kiểm tra dashboard sau khi đăng nhập
Write-Host "`n5. Kiểm tra dashboard..." -ForegroundColor Cyan
try {
    $dashboardResponse = Invoke-WebRequest -Uri "http://localhost:8080/dashboard" -Method GET -WebSession $session -TimeoutSec 15
    
    if ($dashboardResponse.StatusCode -eq 200) {
        Write-Host "✓ Truy cập dashboard thành công" -ForegroundColor Green
        
        # Kiểm tra nội dung dashboard
        if ($dashboardResponse.Content -match "Chào mừng trở lại") {
            Write-Host "✓ Dashboard hiển thị nội dung chào mừng" -ForegroundColor Green
        } else {
            Write-Host "⚠ Dashboard không hiển thị nội dung chào mừng" -ForegroundColor Yellow
        }
        
        if ($dashboardResponse.Content -match "Bài học hoàn thành") {
            Write-Host "✓ Dashboard hiển thị thông tin bài học" -ForegroundColor Green
        } else {
            Write-Host "⚠ Dashboard không hiển thị thông tin bài học" -ForegroundColor Yellow
        }
        
    } else {
        Write-Host "⚠ Dashboard trả về status code: $($dashboardResponse.StatusCode)" -ForegroundColor Yellow
    }
    
} catch {
    Write-Host "✗ Lỗi khi truy cập dashboard: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode
        Write-Host "Status code: $statusCode" -ForegroundColor Yellow
        
        if ($statusCode -eq 500) {
            Write-Host "Lỗi 500 Internal Server Error khi truy cập dashboard" -ForegroundColor Red
            Write-Host "Đây chính là vấn đề cần khắc phục!" -ForegroundColor Red
        }
    }
}

# Kiểm tra logout
Write-Host "`n6. Kiểm tra logout..." -ForegroundColor Cyan
try {
    $logoutResponse = Invoke-WebRequest -Uri "http://localhost:8080/logout" -Method GET -WebSession $session -TimeoutSec 10
    
    if ($logoutResponse.StatusCode -eq 200) {
        Write-Host "✓ Logout thành công" -ForegroundColor Green
    } else {
        Write-Host "⚠ Logout trả về status code: $($logoutResponse.StatusCode)" -ForegroundColor Yellow
    }
    
} catch {
    Write-Host "✗ Lỗi khi logout: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== KẾT QUẢ TEST ===" -ForegroundColor Green
Write-Host "Nếu gặp lỗi 500 Internal Server Error khi truy cập dashboard," -ForegroundColor Yellow
Write-Host "hãy kiểm tra log của ứng dụng để tìm nguyên nhân cụ thể." -ForegroundColor Yellow
Write-Host ""
Write-Host "Các bước khắc phục:" -ForegroundColor Cyan
Write-Host "1. Kiểm tra log ứng dụng trong console" -ForegroundColor White
Write-Host "2. Kiểm tra database schema có đúng không" -ForegroundColor White
Write-Host "3. Kiểm tra các service có bị lỗi không" -ForegroundColor White
Write-Host "4. Kiểm tra template có sử dụng đúng thuộc tính không" -ForegroundColor White
Write-Host ""
Write-Host "Test hoàn tất!" -ForegroundColor Green
