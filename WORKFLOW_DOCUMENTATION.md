# 📋 **BRAINIO - TÀI LIỆU LUỒNG HOẠT ĐỘNG HỆ THỐNG**

**Date:** 2025-08-09  
**Version:** 3.0 (Phase 1 + Phase 2 + Phase 3)  
**Author:** AI Development Team

---

## 🎯 **TỔNG QUAN HỆ THỐNG**

Brainio là nền tảng học ngôn ngữ thông minh với 4 đối tượng chính:
- **System Admin** - Quản lý hệ thống toàn bộ
- **Student Manager** - Quản lý người học
- **Lesson Manager** - Quản lý nội dung bài học
- **Student** - Người học sử dụng hệ thống

---

## 👑 **1. SYSTEM ADMIN - QUẢN LÝ HỆ THỐNG**

### **🔐 Đăng nhập & Khởi tạo**
```mermaid
graph TD
    A[System Admin Login] --> B{Tài khoản mặc định?}
    B -->|Có| C[Đăng nhập thành công]
    B -->|Không| D[Tạo tài khoản Admin đầu tiên]
    D --> C
    C --> E[Dashboard Admin]
    E --> F[Quản lý toàn bộ hệ thống]
```

### **📊 Luồng hoạt động chính**

#### **1.1 Quản lý User Accounts**
```
POST /admin/users/create
- Tạo tài khoản cho Student Manager
- Tạo tài khoản cho Lesson Manager
- Cấp quyền và vai trò

GET /admin/users
- Xem danh sách tất cả users
- Lọc theo role, status

PUT /admin/users/{id}/activate
- Kích hoạt/vô hiệu hóa tài khoản
- Thay đổi quyền hạn
```

#### **1.2 Quản lý Hệ thống**
```
GET /admin/statistics
- Thống kê tổng quan hệ thống
- Số lượng users, courses, exercises
- Performance metrics

GET /admin/logs
- Xem system logs
- Monitor hoạt động hệ thống
- Phát hiện lỗi và sự cố

POST /admin/system/backup
- Backup database
- Export data
- Khôi phục hệ thống
```

#### **1.3 Quản lý Content**
```
GET /admin/languages
POST /admin/languages
- Thêm/sửa/xóa ngôn ngữ
- Cấu hình language settings

GET /admin/courses/all
- Xem tất cả courses của system
- Approve/reject courses
- Quản lý chất lượng content
```

### **🎯 Workflow điển hình:**
1. **Đăng nhập** với tài khoản admin
2. **Kiểm tra dashboard** - thống kê tổng quan
3. **Tạo tài khoản** cho Student Manager và Lesson Manager
4. **Cấu hình hệ thống** - languages, system settings
5. **Monitor hoạt động** - logs, performance, users
6. **Backup & maintenance** - bảo trì hệ thống

---

## 👥 **2. STUDENT MANAGER - QUẢN LÝ NGƯỜI HỌC**

### **🔐 Đăng nhập & Setup**
```mermaid
graph TD
    A[Student Manager Login] --> B[Dashboard Student Management]
    B --> C[Xem danh sách Students]
    C --> D[Quản lý tiến trình học tập]
    D --> E[Hỗ trợ và tư vấn]
    E --> F[Báo cáo và thống kê]
```

### **📊 Luồng hoạt động chính**

#### **2.1 Quản lý Students**
```
GET /api/students
- Xem danh sách tất cả students
- Lọc theo level, progress, status
- Tìm kiếm theo tên, email

GET /api/students/{id}/profile
- Xem chi tiết profile student
- Learning history, achievements
- Progress analysis

PUT /api/students/{id}/support
- Cung cấp hỗ trợ học tập
- Gửi messages, notifications
- Tư vấn learning path
```

#### **2.2 Phân tích & Báo cáo**
```
GET /api/analytics/students/progress
- Thống kê tiến trình học tập
- Identify struggling students
- Performance trends

GET /api/analytics/students/engagement
- Phân tích mức độ tham gia
- Login frequency, session duration
- Engagement patterns

POST /api/reports/student-progress
- Tạo báo cáo chi tiết
- Export data for analysis
- Send reports to stakeholders
```

#### **2.3 Hỗ trợ & Tư vấn**
```
GET /api/support/tickets
- Xem support requests từ students
- Prioritize and respond
- Track resolution status

POST /api/support/intervention
- Can thiệp khi student gặp khó khăn
- Suggest alternative learning paths
- Provide personalized guidance

GET /api/leaderboard/manage
- Quản lý leaderboard
- Organize competitions
- Motivate student engagement
```

### **🎯 Workflow điển hình:**
1. **Đăng nhập** và xem dashboard overview
2. **Kiểm tra daily reports** - students mới, progress updates
3. **Review struggling students** - identify những em cần hỗ trợ
4. **Phân tích data** - learning patterns, engagement metrics
5. **Support activities** - trả lời questions, provide guidance
6. **Create reports** - weekly/monthly progress reports

---

## 📚 **3. LESSON MANAGER - QUẢN LÝ NỘI DUNG**

### **🔐 Đăng nhập & Content Management**
```mermaid
graph TD
    A[Lesson Manager Login] --> B[Content Dashboard]
    B --> C[Tạo/Chỉnh sửa Courses]
    C --> D[Quản lý Lessons & Exercises]
    D --> E[Upload Audio & Media]
    E --> F[Review & Publish Content]
    F --> G[Analytics & Optimization]
```

### **📊 Luồng hoạt động chính**

#### **3.1 Quản lý Courses**
```
GET /api/courses/manage
- Xem tất cả courses được giao quản lý
- Check status: draft, published, archived

POST /api/courses
- Tạo course mới
- Set course metadata: title, description, level
- Configure course structure

PUT /api/courses/{id}
- Chỉnh sửa course content
- Update course information
- Reorganize lesson order
```

#### **3.2 Tạo & Quản lý Lessons**
```
POST /api/lessons
- Tạo lesson mới trong course
- Set learning objectives
- Define lesson structure

PUT /api/lessons/{id}/content
- Thêm/sửa lesson content
- Upload text, images, audio
- Create interactive elements

GET /api/lessons/{id}/analytics
- Xem performance của lesson
- Student completion rates
- Difficulty analysis
```

#### **3.3 Tạo Exercises & Assessments**
```
POST /api/exercises
- Tạo exercise mới
- Multiple choice, fill-in-blank, speaking, etc.
- Set difficulty level và points

POST /api/exercises/bulk-upload
- Upload exercises từ file Excel/CSV
- Batch create multiple exercises
- Validate content format

PUT /api/exercises/{id}/test
- Test exercise functionality
- Preview student experience
- Quality assurance check
```

#### **3.4 Media & Audio Management**
```
POST /api/audio/upload
- Upload pronunciation audio files
- Set audio metadata: speaker, speed, accent
- Link audio to vocabulary/sentences

POST /api/stories/create
- Tạo interactive stories
- Add story slides with questions
- Configure story flow and branches

GET /api/content/analytics
- Analyze content performance
- Most/least popular content
- Student feedback and ratings
```

### **🎯 Workflow điển hình:**
1. **Đăng nhập** và review content dashboard
2. **Plan content creation** - weekly content calendar
3. **Create/update lessons** - develop new lessons or improve existing ones
4. **Upload media content** - audio files, images, interactive elements
5. **Quality testing** - test all exercises and content
6. **Publish & monitor** - publish content and track performance
7. **Analyze & optimize** - review analytics and improve content

---

## 🎓 **4. STUDENT - NGƯỜI HỌC**

### **🔐 Đăng ký & Học tập**
```mermaid
graph TD
    A[Student Registration] --> B[Email Verification]
    B --> C[Placement Test]
    C --> D[Personalized Learning Path]
    D --> E[Daily Learning Activities]
    E --> F[Progress Tracking]
    F --> G[Social Features & Achievements]
```

### **📊 Luồng hoạt động chi tiết**

#### **4.1 Đăng ký & Xác thực**
```
POST /register
- Đăng ký tài khoản mới
- Nhập: username, email, password, fullname
- Hệ thống gửi verification email

GET /verify-email?token={token}
- Click link trong email
- Xác thực tài khoản
- Kích hoạt account

POST /login
- Đăng nhập vào hệ thống
- Hoặc login với Google/Facebook OAuth2
- Redirect to dashboard
```

#### **4.2 Placement Test & Personalization**
```
GET /api/v1/advanced/placement-tests/recommended?languageId=1
- Lấy placement test phù hợp
- Dựa trên language choice và level

POST /api/v1/advanced/placement-tests/{testId}/start
- Bắt đầu làm placement test
- 10-30 câu hỏi tùy test type
- Adaptive difficulty adjustment

POST /api/v1/advanced/placement-tests/results/{resultId}/complete
- Hoàn thành test và nhận kết quả
- Proficiency level (A0-C2)
- Personalized recommendations

GET /api/v1/advanced/learning-paths
- Nhận learning path được tạo tự động
- Adaptive curriculum based on test results
- Suggested next steps
```

#### **4.3 Daily Learning Activities**
```
GET /api/courses
- Xem available courses cho level
- Browse course catalog
- Enroll in courses

GET /api/courses/{id}/lessons
- Xem lessons trong course
- Sequential learning progression
- Unlock mechanism

GET /api/lessons/{id}/exercises
- Access exercises trong lesson
- Multiple exercise types:
  * Multiple choice
  * Fill-in-the-blank
  * Listening comprehension
  * Speaking practice
  * Sentence building
  * Story comprehension

POST /api/exercises/{id}/submit
- Submit exercise answers
- Receive immediate feedback
- Get explanation for wrong answers
- Update progress và points
```

#### **4.4 Advanced Learning Features**
```
GET /api/daily-challenges
- Xem daily challenges available
- Different challenge types daily
- Bonus points và streak rewards

POST /api/daily-challenges/{id}/complete
- Complete daily challenge
- Maintain learning streak
- Earn achievement progress

GET /api/stories
- Browse interactive stories
- Reading comprehension practice
- Immersive learning experience

GET /api/stories/{id}
- Read interactive story
- Answer comprehension questions
- Track reading progress

POST /api/v1/advanced/ai-tutor/start
- Start AI tutor session
- Get help với grammar, vocabulary, pronunciation
- 24/7 conversational assistance

POST /api/v1/advanced/ai-tutor/{sessionId}/message
- Chat with AI tutor
- Ask questions about learning content
- Get personalized explanations
```

#### **4.5 Social Features & Gamification**
```
GET /api/social/friends
- Xem friends list
- Send/accept friend requests
- Compare progress với friends

POST /api/social/friends/add
- Add friends by username
- Build learning community
- Social motivation

GET /api/social/clubs
- Browse available clubs
- Join clubs by interest/level
- Participate in group challenges

POST /api/social/clubs/join
- Join learning clubs
- Collaborate với other learners
- Group competitions

GET /api/achievements
- View available achievements
- Track progress toward goals
- Unlock badges và rewards

GET /api/user/achievements
- See earned achievements
- Progress toward next goals
- Share achievements với friends
```

#### **4.6 Progress Tracking & Analytics**
```
GET /api/user/progress
- View learning progress
- Course completion percentage
- Skill-specific improvements
- Learning streaks và statistics

GET /api/v1/advanced/progress-analysis?languageId=1
- Detailed progress analysis
- Skill strengths và weaknesses
- Personalized recommendations
- Learning velocity tracking

GET /api/user/statistics
- Comprehensive learning stats
- Time spent learning
- Points earned, level achieved
- Comparative performance

GET /api/leaderboard
- View global leaderboard
- Compare với other learners
- Competitive motivation
- Friend rankings
```

#### **4.7 Offline Learning**
```
POST /api/v1/advanced/offline/download
- Download content for offline use
- Lessons, exercises, stories, audio
- Smart content selection

GET /api/v1/advanced/offline/content
- Access downloaded content
- Learn without internet connection
- Sync progress when reconnected

GET /api/v1/advanced/offline/storage
- Manage offline storage
- View storage usage
- Clean up old content
```

### **🎯 Student Learning Workflow:**

#### **📅 Daily Learning Routine:**
1. **Đăng nhập** - check daily progress dashboard
2. **Daily Challenge** - complete today's challenge (5-10 mins)
3. **Main Learning** - continue course lessons (20-30 mins)
4. **Practice Activities** - exercises, speaking practice (10-15 mins)
5. **Social Interaction** - check friends' progress, club activities (5 mins)
6. **AI Tutor Help** - ask questions when stuck (as needed)

#### **📈 Weekly Learning Cycle:**
1. **Monday** - Plan week goals, review progress
2. **Tuesday-Thursday** - Core learning activities
3. **Friday** - Review và practice weak areas
4. **Weekend** - Stories, social features, fun activities

#### **🏆 Long-term Learning Journey:**
1. **Week 1-2** - Placement test, initial courses
2. **Month 1** - Build learning habit, basic proficiency
3. **Month 2-3** - Intermediate content, social features
4. **Month 4+** - Advanced features, AI tutor, specialization

---

## 🔄 **TƯƠNG TÁC GIỮA CÁC ĐỐI TƯỢNG**

### **System Admin ↔ Student Manager**
```
- Admin tạo tài khoản cho Student Manager
- Admin monitor performance của Student Manager
- Student Manager báo cáo về student issues
- Admin provide system updates và new features
```

### **System Admin ↔ Lesson Manager**
```
- Admin tạo tài khoản cho Lesson Manager
- Admin approve/reject content before publishing
- Lesson Manager request new features hoặc tools
- Admin monitor content quality và student feedback
```

### **Student Manager ↔ Students**
```
- Student Manager monitor student progress
- Provide support khi students gặp khó khăn
- Send notifications và guidance messages
- Analyze student data for improvement suggestions
```

### **Lesson Manager ↔ Students**
```
- Lesson Manager create content for students
- Monitor student performance on specific content
- Update content based on student feedback
- Create targeted exercises for skill improvement
```

### **Students ↔ Students (Social Features)**
```
- Friend connections và social learning
- Club participation và group challenges
- Leaderboard competition
- Peer support trong learning community
```

---

## 🛠️ **TECHNICAL WORKFLOW**

### **API Authentication Flow**
```
1. User login → JWT token generation
2. Token validation cho mỗi API request
3. Role-based access control (RBAC)
4. Session management và token refresh
```

### **Data Flow**
```
Frontend → REST API → Service Layer → Repository → Database
                   ↓
Security Layer → Validation → Business Logic → Data Persistence
```

### **AI-Powered Features**
```
User Action → AI Analysis → Personalized Response
           ↓
Progress Data → ML Algorithm → Adaptive Recommendations
             ↓
Learning Pattern → Prediction Model → Optimized Learning Path
```

---

## 📊 **METRICS & MONITORING**

### **System Admin Metrics:**
- Total users, courses, exercises
- System performance và uptime
- Error rates và resolution times
- Feature usage statistics

### **Student Manager Metrics:**
- Student engagement rates
- Learning progression speeds
- Support ticket volumes
- Student satisfaction scores

### **Lesson Manager Metrics:**
- Content completion rates
- Exercise difficulty analysis
- Student feedback ratings
- Content effectiveness scores

### **Student Metrics:**
- Learning streaks và consistency
- Skill progression rates
- Achievement unlock rates
- Social engagement levels

---

## 🎯 **SUCCESS CRITERIA**

### **For System Admin:**
- 99.9% system uptime
- < 2 second average response time
- Zero security incidents
- Smooth user management operations

### **For Student Manager:**
- 90%+ student retention rate
- 4.5+ average student satisfaction
- < 24 hour support response time
- Effective learning intervention

### **For Lesson Manager:**
- 85%+ lesson completion rate
- 4.0+ content quality rating
- Regular content updates
- Data-driven content optimization

### **For Students:**
- Consistent learning progress
- Achievement của learning goals
- High engagement với platform
- Positive learning outcomes

---

## 🚀 **IMPLEMENTATION NOTES**

### **Phase 1 (Core):** ✅ Completed
- Basic user management và authentication
- Course structure và exercise system
- Progress tracking và basic analytics

### **Phase 2 (Social):** ✅ Completed  
- Social features, friends, clubs
- Gamification với achievements
- Stories và interactive content

### **Phase 3 (AI):** ✅ Completed
- Adaptive learning paths
- AI tutor functionality
- Advanced analytics và personalization
- Offline learning capabilities

---

**📋 Tài liệu này mô tả đầy đủ workflow của tất cả đối tượng trong hệ thống Brainio. Mỗi đối tượng có vai trò và luồng hoạt động riêng biệt nhưng tương tác chặt chẽ để tạo nên một ecosystem học tập hoàn chỉnh và hiệu quả.**

*Last updated: 2025-08-09*
