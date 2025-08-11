# Hướng Dẫn Đồng Nhất Giao Diện Mobile và Frontend

## 🎯 Mục tiêu
Đảm bảo giao diện mobile app đồng nhất với giao diện frontend web và các luồng xử lý trong backend.

## 🔄 Luồng dữ liệu đồng nhất

### 1. **API Endpoints**
```
Backend (Spring Boot)     →     Mobile App
/api/courses             →     /courses
/api/lessons             →     /lessons  
/api/exercises           →     /exercises
/api/progress            →     /progress
/api/achievements        →     /achievements
/api/daily-challenges    →     /daily-challenges
/api/stories             →     /stories
/api/leaderboard         →     /leaderboard
```

### 2. **Cấu trúc dữ liệu**
```typescript
// Đồng nhất với backend entities
interface Course {
  id: string;
  title: string;
  description: string;
  language: string;
  difficulty: 'beginner' | 'intermediate' | 'advanced';
  totalLessons: number;
  completedLessons: number;
  progress: number;
  xpReward: number;
  imageUrl?: string;
}

interface Lesson {
  id: string;
  title: string;
  description: string;
  topic: string;
  difficulty: 'beginner' | 'intermediate' | 'advanced';
  xpReward: number;
  progress: number;
  isCompleted: boolean;
  exercises: Exercise[];
  courseId: string;
  orderIndex: number;
  estimatedTime: number;
}
```

## 📱 Giao diện Mobile đồng nhất

### 1. **Dashboard (Trang chủ)**
- **Header**: Thông tin người dùng, level, XP, streak
- **Thống kê**: Tổng bài học, độ chính xác, tổng XP
- **Tiến độ**: Progress bar ngày hôm nay
- **Daily Challenges**: Thử thách hôm nay
- **Achievements**: Thành tích gần đây
- **Bài học tiếp theo**: Danh sách bài học cần hoàn thành
- **Quick Actions**: Luyện tập, Khám phá, Hồ sơ

### 2. **Lessons (Bài học)**
- Danh sách bài học theo khóa học
- Progress bar cho từng bài học
- XP reward hiển thị rõ ràng
- Trạng thái hoàn thành

### 3. **Practice (Luyện tập)**
- Các loại bài tập: translate, multiple choice, fill blank, matching, speech
- Hiển thị XP reward
- Giải thích đáp án
- Progress tracking

### 4. **Profile (Hồ sơ)**
- Thông tin cá nhân
- Thống kê học tập
- Achievements
- Leaderboard ranking

## 🔧 Cấu hình và Setup

### 1. **Tự động tìm IP**
```bash
npm run find-ip
```

### 2. **Khởi động ứng dụng**
```bash
npm run setup  # Tự động tìm IP và khởi động
# hoặc
npm start      # Khởi động thủ công
```

### 3. **Kiểm tra kết nối backend**
- Đảm bảo Spring Boot backend đang chạy trên port 8080
- Mobile và máy tính phải cùng mạng WiFi
- Test API endpoints bằng component ApiTest

## 📊 Kiểm tra tính đồng nhất

### 1. **API Response Format**
```typescript
interface ApiResponse<T> {
  success: boolean;
  data?: T;
  message?: string;
  error?: string;
}
```

### 2. **Error Handling**
- Network errors
- Validation errors
- Authentication errors
- Server errors

### 3. **Loading States**
- Skeleton loading
- Progress indicators
- Empty states
- Error states

## 🚀 Tính năng đặc biệt cho Mobile

### 1. **Offline Mode**
- Cache dữ liệu locally
- Sync khi có kết nối
- Offline exercises

### 2. **Push Notifications**
- Daily challenges
- Achievement unlocks
- Streak reminders

### 3. **Speech Recognition**
- Speech exercises
- Pronunciation practice
- Voice commands

## 🔍 Testing và Validation

### 1. **API Testing**
```bash
# Test backend connection
npm run test:api

# Test mobile app
npm run test:mobile
```

### 2. **UI Consistency Check**
- So sánh với frontend web
- Kiểm tra responsive design
- Validate data flow

### 3. **Performance Testing**
- Load time
- Memory usage
- Battery consumption

## 📝 Checklist đồng nhất

- [ ] API endpoints khớp với backend
- [ ] Data structures đồng nhất
- [ ] Error handling nhất quán
- [ ] Loading states phù hợp
- [ ] UI components tương tự frontend
- [ ] Navigation flow logic
- [ ] Authentication flow
- [ ] Offline capabilities
- [ ] Performance optimization

## 🆘 Troubleshooting

### 1. **API Connection Issues**
- Kiểm tra IP address
- Verify backend port (8080)
- Check network connectivity
- Review CORS configuration

### 2. **Data Mismatch**
- Compare API responses
- Check data transformation
- Validate interfaces
- Review backend entities

### 3. **UI Inconsistencies**
- Compare with frontend templates
- Check component props
- Validate styling
- Review responsive design

## 📚 Tài liệu tham khảo

- [Backend API Documentation](../API_DOCUMENTATION.md)
- [Frontend Templates](../src/main/resources/templates/)
- [Mobile App Structure](./app/)
- [API Service](./services/api.ts)
- [Configuration](./config/api.ts)
