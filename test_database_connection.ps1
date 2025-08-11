# Script Test Database Connection Brainio
Write-Host "=== TEST DATABASE CONNECTION BRAINIO ===" -ForegroundColor Green

# Test 1: Kiem tra SQL Server connection
Write-Host "`n1. Kiem tra SQL Server connection..." -ForegroundColor Yellow
try {
    $connectionString = "Server=localhost,1433;Database=master;User Id=sa;Password=Ntqtrang@3110;Encrypt=true;TrustServerCertificate=true"
    $connection = New-Object System.Data.SqlClient.SqlConnection($connectionString)
    $connection.Open()
    Write-Host "OK Ket noi SQL Server thanh cong" -ForegroundColor Green
    $connection.Close()
} catch {
    Write-Host "Loi ket noi SQL Server: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 2: Kiem tra database brainio
Write-Host "`n2. Kiem tra database brainio..." -ForegroundColor Yellow
try {
    $connectionString = "Server=localhost,1433;Database=brainio;User Id=sa;Password=Ntqtrang@3110;Encrypt=true;TrustServerCertificate=true"
    $connection = New-Object System.Data.SqlClient.SqlConnection($connectionString)
    $connection.Open()
    Write-Host "OK Ket noi database brainio thanh cong" -ForegroundColor Green
    
    # Kiem tra bang users
    $query = "SELECT COUNT(*) as user_count FROM users"
    $command = New-Object System.Data.SqlClient.SqlCommand($query, $connection)
    $result = $command.ExecuteScalar()
    Write-Host "So luong users trong database: $result" -ForegroundColor Cyan
    
    $connection.Close()
} catch {
    Write-Host "Loi ket noi database brainio: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 3: Kiem tra Spring Security user
Write-Host "`n3. Kiem tra Spring Security user..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/login" -Method GET -ErrorAction Stop
    Write-Host "OK Spring Security login page hoat dong" -ForegroundColor Green
} catch {
    Write-Host "Loi Spring Security login page: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== HOAN THANH TEST DATABASE CONNECTION ===" -ForegroundColor Green
