# Hướng Dẫn Triển Khai Ứng Dụng Mobile Brainio

## 📱 Tổng Quan

Ứng dụng Brainio Mobile được xây dựng bằng React Native với Expo, cung cấp trải nghiệm học ngôn ngữ tối ưu trên thiết bị di động.

## 🚀 Bước 1: Chuẩn Bị Môi Trường

### Yêu Cầu Hệ Thống
- Node.js 18+ 
- npm hoặc yarn
- Expo CLI
- Android Studio (cho Android)
- Xcode (cho iOS - chỉ macOS)

### Cài Đặt Dependencies
```bash
cd brainio-expo
npm install
```

### Cài Đặt Expo CLI
```bash
npm install -g @expo/cli
```

## 🔧 Bước 2: Cấu Hình

### 1. Cập Nhật API Configuration
Chỉnh sửa `config/api.ts`:
```typescript
export const API_CONFIG = {
  BASE_URL: 'https://your-production-api.com/api', // URL production
  TIMEOUT: 10000,
  MAX_RETRIES: 3,
  RETRY_DELAY: 1000,
};
```

### 2. Cập Nhật App Configuration
Chỉnh sửa `app.json`:
- Thay `your-project-id-here` bằng Project ID thực tế từ Expo
- Cập nhật `bundleIdentifier` và `package` nếu cần

### 3. Cấu Hình EAS Build
```bash
npx eas build:configure
```

## 📱 Bước 3: Phát Triển & Kiểm Thử

### Chạy Ứng Dụng
```bash
# Development
npm start

# Android
npm run android

# iOS
npm run ios

# Web
npm run web
```

### Kiểm Thử Trên Thiết Bị Thật
1. Cài đặt Expo Go app trên thiết bị
2. Quét QR code từ terminal
3. Kiểm tra các tính năng chính

## 🏗️ Bước 4: Build Production

### 1. Build Android APK
```bash
npm run build:android
```

### 2. Build iOS IPA
```bash
npm run build:ios
```

### 3. Build Preview (Internal Testing)
```bash
npx eas build --platform android --profile preview
npx eas build --platform ios --profile preview
```

## 📤 Bước 5: Triển Khai

### 1. Submit Android
```bash
npm run submit:android
```

### 2. Submit iOS
```bash
npm run submit:ios
```

### 3. Triển Khai Web
```bash
npx expo export:web
npx serve web-build
```

## 🔐 Bước 6: Bảo Mật & Production

### 1. Environment Variables
Tạo file `.env`:
```env
NODE_ENV=production
API_BASE_URL=https://your-production-api.com
EXPO_PROJECT_ID=your-project-id
```

### 2. API Security
- Sử dụng HTTPS
- Implement API rate limiting
- Validate input data
- Sử dụng JWT tokens

### 3. App Store Optimization
- Tối ưu metadata
- Screenshots chất lượng cao
- Mô tả hấp dẫn
- Keywords phù hợp

## 📊 Bước 7: Monitoring & Analytics

### 1. Crash Reporting
```bash
npx expo install expo-crashes
```

### 2. Performance Monitoring
```bash
npx expo install expo-performance
```

### 3. Analytics
```bash
npx expo install expo-analytics
```

## 🚨 Troubleshooting

### Lỗi Thường Gặp

#### 1. Build Failures
```bash
# Clear cache
npx expo start --clear

# Reset project
npm run reset-project
```

#### 2. API Connection Issues
- Kiểm tra network configuration
- Verify API endpoints
- Check CORS settings

#### 3. Permission Issues
- Kiểm tra app permissions trong `app.json`
- Test trên thiết bị thật

## 📋 Checklist Triển Khai

### Pre-Deployment
- [ ] Tất cả tests pass
- [ ] API endpoints hoạt động
- [ ] Offline mode tested
- [ ] Push notifications configured
- [ ] App icons và splash screens ready
- [ ] Privacy policy và terms of service

### Deployment
- [ ] Production build successful
- [ ] App store metadata ready
- [ ] Screenshots updated
- [ ] Version numbers incremented
- [ ] Release notes prepared

### Post-Deployment
- [ ] Monitor crash reports
- [ ] Track user analytics
- [ ] Monitor API performance
- [ ] User feedback collection
- [ ] Bug fixes và updates

## 🔄 CI/CD Pipeline

### GitHub Actions Example
```yaml
name: Build and Deploy
on:
  push:
    branches: [main]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - uses: actions/setup-node@v2
        with:
          node-version: '18'
      - run: npm ci
      - run: npm run build:android
      - run: npm run build:ios
```

## 📱 Tính Năng Mobile

### 1. Offline Mode
- Lưu trữ bài học locally
- Sync khi có kết nối mạng
- Queue system cho updates

### 2. Push Notifications
- Nhắc nhở học tập hàng ngày
- Thông báo bài học mới
- Streak reminders

### 3. Adaptive Learning
- Phân tích learning patterns
- Personalized recommendations
- Difficulty adjustment

### 4. Speech Recognition
- Text-to-speech
- Voice recording
- Pronunciation practice

## 🌐 Multi-Platform Support

### Android
- Minimum SDK: 21 (Android 5.0)
- Target SDK: 33 (Android 13)
- Permissions: Camera, Microphone, Storage

### iOS
- Minimum iOS: 13.0
- Target iOS: 16.0
- Permissions: Camera, Microphone, Photo Library

### Web
- Progressive Web App (PWA)
- Service Worker support
- Offline functionality

## 📈 Performance Optimization

### 1. Image Optimization
- Lazy loading
- Progressive images
- WebP format support

### 2. Code Splitting
- Dynamic imports
- Lazy component loading
- Bundle size optimization

### 3. Caching Strategy
- HTTP caching
- Local storage
- Memory management

## 🔧 Maintenance

### Regular Updates
- Dependencies updates
- Security patches
- Performance improvements
- Feature additions

### Monitoring
- App performance
- User engagement
- Crash reports
- API response times

## 📞 Hỗ Trợ

### Development Team
- Frontend: React Native/Expo
- Backend: Spring Boot
- Database: PostgreSQL
- Infrastructure: Docker, AWS

### Contact
- Email: support@brainio.com
- Documentation: docs.brainio.com
- GitHub: github.com/brainio/mobile

---

**Lưu ý**: Đây là hướng dẫn cơ bản. Vui lòng tham khảo tài liệu chính thức của Expo và React Native để biết thêm chi tiết.
