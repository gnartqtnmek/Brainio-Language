# Test Mobile API Endpoints
Write-Host "Testing Mobile API Endpoints..." -ForegroundColor Green

# Test 1: Login API
Write-Host "`n1. Testing Login API..." -ForegroundColor Yellow
try {
    $loginBody = @{
        username = "testuser"
        password = "password123"
    } | ConvertTo-Json
    
    $loginResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" -Method POST -ContentType "application/json" -Body $loginBody
    Write-Host "Login Response Status: $($loginResponse.StatusCode)" -ForegroundColor Green
    Write-Host "Login Response Content: $($loginResponse.Content)" -ForegroundColor Green
} catch {
    Write-Host "Login Error: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        Write-Host "Status Code: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
    }
}

# Test 2: Register API
Write-Host "`n2. Testing Register API..." -ForegroundColor Yellow
try {
    $registerBody = @{
        username = "newuser"
        email = "newuser@example.com"
        password = "password123"
        firstName = "New"
        lastName = "User"
    } | ConvertTo-Json
    
    $registerResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/register" -Method POST -ContentType "application/json" -Body $registerBody
    Write-Host "Register Response Status: $($registerResponse.StatusCode)" -ForegroundColor Green
    Write-Host "Register Response Content: $($registerResponse.Content)" -ForegroundColor Green
} catch {
    Write-Host "Register Error: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        Write-Host "Status Code: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
    }
}

# Test 3: Mobile API - Courses
Write-Host "`n3. Testing Mobile Courses API..." -ForegroundColor Yellow
try {
    $coursesResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/mobile/courses" -Method GET
    Write-Host "Courses Response Status: $($coursesResponse.StatusCode)" -ForegroundColor Green
    Write-Host "Courses Response Content: $($coursesResponse.Content)" -ForegroundColor Green
} catch {
    Write-Host "Courses Error: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        Write-Host "Status Code: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
    }
}

Write-Host "`nAPI Testing Complete!" -ForegroundColor Green
