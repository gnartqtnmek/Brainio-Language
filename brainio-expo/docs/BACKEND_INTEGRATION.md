# Hướng dẫn kết nối Mobile App với Backend

## 1. Cấu hình Backend URL

### Bước 1: Tìm IP máy tính của bạn
- **Windows**: Mở Command Prompt và gõ `ipconfig`
- **Mac/Linux**: Mở Terminal và gõ `ifconfig` hoặc `ip addr`
- Tìm địa chỉ IP local (thường là `192.168.x.x` hoặc `10.0.x.x`)

### Bước 2: Cập nhật file config
Sửa file `config/api.ts`:
```typescript
export const API_CONFIG = {
  BASE_URL: 'http://YOUR_IP_ADDRESS:3000/api', // Thay YOUR_IP_ADDRESS
  // ...
};
```

## 2. Kiểm tra kết nối

### Bước 1: Test API endpoint
```bash
curl http://YOUR_IP_ADDRESS:3000/api/health
```

### Bước 2: Kiểm tra CORS (nếu cần)
Đảm bảo backend cho phép requests từ mobile app.

## 3. Cấu hình môi trường

### Development
- Sử dụng IP local của máy
- Port thường là 3000, 8000, hoặc 5000

### Production
- Sử dụng domain thực tế
- HTTPS bắt buộc

## 4. Troubleshooting

### Lỗi thường gặp:
1. **Connection refused**: Kiểm tra IP và port
2. **CORS error**: Cấu hình backend cho phép mobile app
3. **Timeout**: Tăng `TIMEOUT` trong config

### Debug:
- Kiểm tra console log trong mobile app
- Sử dụng network inspector trong DevTools
- Test API bằng Postman hoặc curl

## 5. Bảo mật

- Sử dụng HTTPS cho production
- Implement token authentication
- Validate input data
- Rate limiting nếu cần

## 6. Testing

### Test các endpoint chính:
- `/api/auth/login`
- `/api/lessons`
- `/api/user/profile`

### Test offline handling:
- Kiểm tra app hoạt động khi không có internet
- Implement retry mechanism
- Cache data khi cần thiết 