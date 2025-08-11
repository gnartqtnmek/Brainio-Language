# 🧠 Brainio - Language Learning Platform

Brainio là một ứng dụng học ngoại ngữ tương tự như Duolingo, được xây dựng bằng Spring Boot với giao diện web hiện đại và trải nghiệm người dùng tuyệt vời.

## ✨ Tính năng chính

### 🎯 Học tập tương tác
- **Bài học đa dạng**: Vocabulary, Grammar, Listening, Speaking, Reading, Writing
- **Bài tập thông minh**: Multiple choice, Fill in the blank, Translation, Matching
- **Hệ thống điểm**: Theo dõi tiến độ và thành tích học tập
- **Streak tracking**: Khuyến khích học tập hàng ngày

### 👥 Hệ thống người dùng
- **Đăng ký/Đăng nhập**: Hệ thống xác thực an toàn
- **Hồ sơ cá nhân**: Quản lý thông tin và tiến độ học tập
- **Leaderboard**: Bảng xếp hạng người dùng
- **Thành tích**: Hệ thống badge và achievement

### 🌍 Đa ngôn ngữ
- **8 ngôn ngữ**: English, Vietnamese, French, German, Spanish, Japanese, Korean, Chinese
- **Khóa học phân cấp**: Beginner, Intermediate, Advanced
- **Nội dung phong phú**: Từ vựng, ngữ pháp, hội thoại

### 📊 Theo dõi tiến độ
- **Thống kê chi tiết**: Số bài học hoàn thành, điểm số, streak
- **Biểu đồ tiến độ**: Trực quan hóa quá trình học tập
- **Lịch sử học tập**: Theo dõi các hoạt động gần đây

## 🚀 Công nghệ sử dụng

### Backend
- **Spring Boot 3.5.4**: Framework chính
- **Spring Security**: Bảo mật và xác thực
- **Spring Data JPA**: Tương tác cơ sở dữ liệu
- **SQL Server**: Cơ sở dữ liệu chính (có thể dùng H2 cho development)
- **Lombok**: Giảm boilerplate code
- **Thymeleaf**: Template engine

### Frontend
- **Bootstrap 5**: Framework CSS
- **Font Awesome**: Icon library
- **Google Fonts**: Typography
- **Vanilla JavaScript**: Tương tác client-side

### Công cụ phát triển
- **Maven**: Quản lý dependencies
- **Spring DevTools**: Hot reload
- **SQL Server Management Studio**: Quản lý database (production)
- **H2 Console**: Quản lý database (development)

## 📋 Yêu cầu hệ thống

- **Java 21**: Runtime environment
- **Maven 3.6+**: Build tool
- **SQL Server 2019+**: Database server (cho production)
- **Memory**: Tối thiểu 512MB RAM
- **Storage**: 100MB free space

## 🛠️ Cài đặt và chạy

### 1. Clone repository
```bash
git clone <repository-url>
cd Brainio
```

### 2. Cài đặt dependencies
```bash
mvn clean install
```

### 3. Chạy ứng dụng

#### Development (H2 Database)
```bash
mvn spring-boot:run -Dspring.profiles.active=dev
```

#### Production (SQL Server)
```bash
mvn spring-boot:run -Dspring.profiles.active=prod
```

### 4. Truy cập ứng dụng
- **URL chính**: http://localhost:8080
- **H2 Console** (development): http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:brainio`
  - Username: `sa`
  - Password: `password`

## 🗄️ Cấu hình Database

### SQL Server Setup (Production)

1. **Cài đặt SQL Server**
   - Tải và cài đặt SQL Server 2019+ từ Microsoft
   - Hoặc sử dụng SQL Server Express (miễn phí)

2. **Tạo Database**
   ```sql
   CREATE DATABASE brainio;
   ```

3. **Cấu hình Connection**
   - Cập nhật `application-prod.properties` với thông tin SQL Server của bạn
   - Đảm bảo SQL Server đang chạy trên port 1433
   - Kiểm tra firewall settings

### H2 Database (Development)
- Sử dụng profile `dev` để chạy với H2 database
- Dữ liệu sẽ được tạo tự động khi khởi động ứng dụng

## 👤 Tài khoản mẫu

### 🎓 Người học (STUDENT)
- **Username**: `demo_student`
- **Password**: `student123`
- **Role**: STUDENT
- **Quyền**: Đăng ký tự do, học tập, xem tiến độ

### 👨‍💼 Quản lý người học (STUDENT_MANAGER)
- **Username**: `student_manager`
- **Password**: `manager123`
- **Role**: STUDENT_MANAGER
- **Quyền**: Quản lý danh sách người học, xem thống kê

### 📚 Quản lý bài học (LESSON_MANAGER)
- **Username**: `lesson_manager`
- **Password**: `lesson123`
- **Role**: LESSON_MANAGER
- **Quyền**: Quản lý khóa học, bài học, bài tập

### ⚙️ Quản lý hệ thống (SYSTEM_ADMIN)
- **Username**: `system_admin`
- **Password**: `admin123`
- **Role**: SYSTEM_ADMIN
- **Quyền**: Quản lý toàn bộ hệ thống, tạo tài khoản quản lý

## 📁 Cấu trúc dự án

```
Brainio/
├── src/
│   ├── main/
│   │   ├── java/com/example/Brainio/
│   │   │   ├── config/           # Cấu hình ứng dụng
│   │   │   ├── controller/       # REST Controllers
│   │   │   ├── entity/          # JPA Entities
│   │   │   ├── repository/      # Data Access Layer
│   │   │   └── service/         # Business Logic
│   │   └── resources/
│   │       ├── static/          # CSS, JS, Images
│   │       ├── templates/       # Thymeleaf templates
│   │       └── application.properties
│   └── test/                    # Unit tests
├── pom.xml                      # Maven configuration
└── README.md                    # Documentation
```

## 🗄️ Cấu trúc cơ sở dữ liệu

### Entities chính
- **User**: Thông tin người dùng và thành tích
- **Language**: Ngôn ngữ được hỗ trợ
- **Course**: Khóa học theo ngôn ngữ và cấp độ
- **Lesson**: Bài học trong khóa học
- **Exercise**: Bài tập trong bài học
- **ExerciseOption**: Lựa chọn cho bài tập
- **UserProgress**: Tiến độ học tập của người dùng

## 🎨 Giao diện

### Design System
- **Primary Color**: #58CC02 (Green)
- **Secondary Color**: #1CB0F6 (Blue)
- **Accent Color**: #FFC800 (Yellow)
- **Typography**: Inter font family
- **Icons**: Font Awesome 6.0

### Responsive Design
- **Mobile-first**: Tối ưu cho thiết bị di động
- **Bootstrap Grid**: Layout system linh hoạt
- **Touch-friendly**: Tương tác tốt trên mobile

## 🔧 Cấu hình

### Database Configuration
```properties
# H2 Database (Development)
spring.datasource.url=jdbc:h2:mem:brainio
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=password

# MySQL/PostgreSQL (Production)
# spring.datasource.url=jdbc:mysql://localhost:3306/brainio
# spring.datasource.username=root
# spring.datasource.password=password
```

### Security Configuration
```properties
# JWT Secret (Production)
# jwt.secret=your-secret-key
# jwt.expiration=86400000
```

## 🚀 Deployment

### Docker (Recommended)
```dockerfile
FROM openjdk:21-jdk-slim
COPY target/Brainio-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]
```

### Traditional Deployment
1. Build JAR file: `mvn clean package`
2. Run: `java -jar target/Brainio-0.0.1-SNAPSHOT.jar`

## 🧪 Testing

### Unit Tests
```bash
mvn test
```

### Integration Tests
```bash
mvn verify
```

### Manual Testing
1. Đăng ký tài khoản mới
2. Đăng nhập và khám phá dashboard
3. Thử các khóa học và bài học
4. Kiểm tra hệ thống điểm và streak

## 🔮 Tính năng tương lai

### Phase 2
- [ ] **AI Integration**: Chatbot hỗ trợ học tập
- [ ] **Speech Recognition**: Nhận diện giọng nói
- [ ] **Gamification**: Thêm mini-games
- [ ] **Social Features**: Kết bạn, nhóm học tập

### Phase 3
- [ ] **Mobile App**: React Native/Flutter
- [ ] **Offline Mode**: Học tập không cần internet
- [ ] **Advanced Analytics**: Phân tích hành vi học tập
- [ ] **Multi-language UI**: Giao diện đa ngôn ngữ

## 🤝 Đóng góp

### Cách đóng góp
1. Fork repository
2. Tạo feature branch: `git checkout -b feature/AmazingFeature`
3. Commit changes: `git commit -m 'Add some AmazingFeature'`
4. Push to branch: `git push origin feature/AmazingFeature`
5. Tạo Pull Request

### Coding Standards
- **Java**: Google Java Style Guide
- **HTML/CSS**: Bootstrap conventions
- **JavaScript**: ESLint configuration
- **Git**: Conventional Commits

## 📄 License

Dự án này được phân phối dưới giấy phép MIT. Xem file `LICENSE` để biết thêm chi tiết.

## 📞 Liên hệ

- **Email**: support@brainio.com
- **Website**: https://brainio.com
- **GitHub**: https://github.com/brainio

## 🙏 Acknowledgments

- **Duolingo**: Inspiration cho thiết kế gamification
- **Spring Boot**: Framework tuyệt vời cho backend
- **Bootstrap**: CSS framework cho frontend
- **Font Awesome**: Icon library

---

**Made with ❤️ by Brainio Team** 