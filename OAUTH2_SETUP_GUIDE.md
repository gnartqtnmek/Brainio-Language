# 🚀 Hướng dẫn Setup OAuth2 cho Brainio

## 📋 Tổng quan
Để sử dụng đăng nhập bằng Google và Facebook, bạn cần tạo ứng dụng trên các nền tảng tương ứng và lấy Client ID/Secret.

## 🔐 Google OAuth2 Setup

### Bước 1: Tạo Google Cloud Project
1. Truy cập [Google Cloud Console](https://console.cloud.google.com/)
2. Tạo project mới hoặc chọn project có sẵn
3. Đặt tên project (ví dụ: "Brainio OAuth2")

### Bước 2: Enable APIs
1. Vào **APIs & Services** > **Library**
2. Tìm và enable các API sau:
   - **Google+ API**
   - **Google OAuth2 API**

### Bước 3: Tạo OAuth 2.0 Credentials
1. Vào **APIs & Services** > **Credentials**
2. Click **Create Credentials** > **OAuth 2.0 Client IDs**
3. Chọn **Web application**
4. Điền thông tin:
   - **Name**: Brainio Web Client
   - **Authorized redirect URIs**: `http://localhost:8080/login/oauth2/code/google`
5. Click **Create**

### Bước 4: Lấy thông tin
- **Client ID**: Copy từ màn hình tạo credentials
- **Client Secret**: Copy từ màn hình tạo credentials

## 📘 Facebook OAuth2 Setup

### Bước 1: Tạo Facebook App
1. Truy cập [Facebook Developers](https://developers.facebook.com/)
2. Click **Create App**
3. Chọn **Consumer** > **Next**
4. Điền thông tin app:
   - **App Name**: Brainio
   - **Contact Email**: email của bạn
5. Click **Create App**

### Bước 2: Thêm Facebook Login
1. Trong dashboard app, click **Add Product**
2. Tìm **Facebook Login** > **Set Up**
3. Chọn **Web** platform
4. Điền **Site URL**: `http://localhost:8080`

### Bước 3: Cấu hình OAuth
1. Vào **Facebook Login** > **Settings**
2. Thêm **Valid OAuth Redirect URIs**:
   - `http://localhost:8080/login/oauth2/code/facebook`
3. Lưu thay đổi

### Bước 4: Lấy thông tin
- **App ID**: Hiển thị ở dashboard
- **App Secret**: Vào **Settings** > **Basic** > **App Secret** > **Show**

## ⚙️ Cập nhật application.properties

Sau khi có Client ID và Secret, cập nhật file `src/main/resources/application.properties`:

```properties
# Google OAuth2
spring.security.oauth2.client.registration.google.client-id=YOUR_ACTUAL_GOOGLE_CLIENT_ID
spring.security.oauth2.client.registration.google.client-secret=YOUR_ACTUAL_GOOGLE_CLIENT_SECRET

# Facebook OAuth2
spring.security.oauth2.client.registration.facebook.client-id=YOUR_ACTUAL_FACEBOOK_APP_ID
spring.security.oauth2.client.registration.facebook.client-secret=YOUR_ACTUAL_FACEBOOK_APP_SECRET
```

## 🧪 Test OAuth2

1. Khởi động ứng dụng: `mvn spring-boot:run`
2. Truy cập: `http://localhost:8080/login`
3. Click nút **Google** hoặc **Facebook**
4. Nếu setup đúng, sẽ chuyển hướng đến trang đăng nhập của provider
5. Sau khi đăng nhập thành công, sẽ quay về Brainio

## ❗ Lưu ý quan trọng

### Google OAuth2
- **Authorized redirect URIs** phải chính xác: `http://localhost:8080/login/oauth2/code/google`
- Không được có dấu `/` ở cuối
- Nếu deploy production, thay `localhost:8080` bằng domain thực

### Facebook OAuth2
- App phải ở chế độ **Development** để test
- **Valid OAuth Redirect URIs** phải chính xác
- Cần thêm domain vào **App Domains** nếu deploy production

## 🔒 Bảo mật

- **KHÔNG BAO GIỜ** commit Client Secret vào Git
- Sử dụng environment variables hoặc external configuration
- Rotate Client Secret định kỳ
- Monitor OAuth2 usage logs

## 🆘 Troubleshooting

### Lỗi "Invalid redirect_uri"
- Kiểm tra redirect URI trong Google Cloud Console/Facebook App
- Đảm bảo URI chính xác, không có dấu `/` thừa

### Lỗi "Client not found"
- Kiểm tra Client ID/Secret đã copy đúng chưa
- Đảm bảo đã restart ứng dụng sau khi cập nhật properties

### Lỗi "Scope not allowed"
- Kiểm tra scope trong OAuth2Config.java
- Đảm bảo API đã được enable trên Google Cloud Console

## 📞 Hỗ trợ

Nếu gặp vấn đề, kiểm tra:
1. Logs ứng dụng (console output)
2. Network tab trong browser DevTools
3. OAuth2 provider error messages
4. Spring Security debug logs
