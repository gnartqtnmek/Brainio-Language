# Brainio - Ứng dụng học ngoại ngữ

Brainio là một ứng dụng học ngoại ngữ được xây dựng bằng React Native và Expo, lấy cảm hứng từ Duolingo. Ứng dụng cung cấp trải nghiệm học tập tương tác và thú vị cho người dùng.

## Tính năng chính

### 🏠 Trang chủ
- **Dashboard cá nhân**: Hiển thị tiến độ học tập hàng ngày
- **Streak counter**: Theo dõi chuỗi ngày học liên tiếp
- **Bài học tiếp theo**: Gợi ý các bài học cần hoàn thành
- **Thống kê**: Hiển thị tổng số bài học, điểm XP và ngày liên tiếp

### 📚 Bài học
- **Chủ đề đa dạng**: Cơ bản, Giao tiếp, Ngữ pháp
- **Tiến độ trực quan**: Thanh tiến độ cho từng bài học
- **Hệ thống XP**: Nhận điểm kinh nghiệm khi hoàn thành bài học
- **Trạng thái bài học**: Hiển thị bài học đã hoàn thành và chưa hoàn thành

### 🧠 Luyện tập
- **Thử thách hàng ngày**: Các mục tiêu học tập hàng ngày
- **Loại bài tập đa dạng**:
  - Dịch câu
  - Chọn từ đúng
  - Sắp xếp từ
  - Nghe và chọn
  - Điền từ còn thiếu
  - Ghép từ
- **Độ khó**: Phân loại bài tập theo mức độ khó dễ

### 👤 Hồ sơ
- **Thông tin cá nhân**: Avatar và thông tin người dùng
- **Thành tích**: Hệ thống achievement với các badge
- **Thống kê chi tiết**: Giờ học, bài tập hoàn thành, độ chính xác
- **Cài đặt**: Tùy chỉnh thông báo, âm thanh, ngôn ngữ

### 🎯 Bài học tương tác
- **Giao diện trực quan**: Thiết kế đẹp mắt và dễ sử dụng
- **Phản hồi tức thì**: Hiển thị kết quả đúng/sai ngay lập tức
- **Giải thích chi tiết**: Cung cấp lý do cho mỗi câu trả lời
- **Modal thành tích**: Hiển thị kết quả cuối bài học với animation

## Công nghệ sử dụng

- **React Native**: Framework chính
- **Expo**: Platform để phát triển và build
- **TypeScript**: Ngôn ngữ lập trình
- **Expo Router**: Navigation
- **React Hooks**: State management
- **StyleSheet**: Styling

## Cấu trúc dự án

```
Brainio/
├── app/
│   ├── (tabs)/
│   │   ├── index.tsx          # Trang chủ
│   │   ├── lessons.tsx        # Danh sách bài học
│   │   ├── practice.tsx       # Luyện tập
│   │   └── profile.tsx        # Hồ sơ người dùng
│   ├── lesson/
│   │   └── [id].tsx           # Bài học chi tiết
│   └── _layout.tsx            # Layout chính
├── components/
│   ├── AchievementModal.tsx   # Modal thành tích
│   ├── ThemedText.tsx         # Component text
│   ├── ThemedView.tsx         # Component view
│   └── ui/
│       └── IconSymbol.tsx     # Icon component
├── constants/
│   └── Colors.ts              # Màu sắc theme
└── hooks/
    └── useColorScheme.ts      # Hook theme
```

## Cách chạy ứng dụng

1. **Cài đặt dependencies**:
   ```bash
   npm install
   ```

2. **Chạy ứng dụng**:
   ```bash
   npm start
   ```

3. **Chạy trên thiết bị**:
   - iOS: `npm run ios`
   - Android: `npm run android`
   - Web: `npm run web`

## Tính năng nổi bật

### 🎨 Thiết kế UI/UX
- **Responsive design**: Tương thích với nhiều kích thước màn hình
- **Dark/Light mode**: Hỗ trợ chế độ tối và sáng
- **Smooth animations**: Chuyển động mượt mà
- **Intuitive navigation**: Điều hướng trực quan

### 🏆 Gamification
- **Hệ thống XP**: Tích lũy điểm kinh nghiệm
- **Streak counter**: Khuyến khích học tập liên tục
- **Achievements**: Hệ thống thành tích
- **Progress tracking**: Theo dõi tiến độ chi tiết

### 📊 Analytics
- **Learning statistics**: Thống kê học tập
- **Performance tracking**: Theo dõi hiệu suất
- **Goal setting**: Thiết lập mục tiêu học tập

## Roadmap

### Phiên bản tiếp theo
- [ ] **Hệ thống âm thanh**: Phát âm và nghe
- [ ] **Đa ngôn ngữ**: Hỗ trợ nhiều ngôn ngữ học
- [ ] **Social features**: Chia sẻ thành tích
- [ ] **Offline mode**: Học tập không cần internet
- [ ] **Personalized learning**: Học tập theo cá nhân hóa
- [ ] **Advanced exercises**: Bài tập nâng cao
- [ ] **Leaderboard**: Bảng xếp hạng
- [ ] **Push notifications**: Thông báo nhắc nhở học tập

## Đóng góp

Chúng tôi hoan nghênh mọi đóng góp! Hãy tạo issue hoặc pull request để cải thiện ứng dụng.

## License

MIT License - xem file LICENSE để biết thêm chi tiết.

---

**Brainio** - Học ngoại ngữ một cách thông minh và hiệu quả! 🚀
