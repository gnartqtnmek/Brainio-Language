# Hướng Dẫn Đăng Nhập Brainio

## Tài Khoản Hệ Thống

### 1. System Administrator
- **Username:** `system_admin`
- **Password:** `admin123`
- **Role:** SYSTEM_ADMIN
- **Quyền:** Quản lý toàn bộ hệ thống

### 2. Student Manager
- **Username:** `student_manager`
- **Password:** `manager123`
- **Role:** STUDENT_MANAGER
- **Quyền:** Quản lý học viên

### 3. Lesson Manager
- **Username:** `lesson_manager`
- **Password:** `lesson123`
- **Role:** LESSON_MANAGER
- **Quyền:** Quản lý bài học

## Tài Khoản Học Viên (Student)

### 4. Demo Student
- **Username:** `demo_student`
- **Password:** `123456` ⭐ **MỚI CẬP NHẬT**
- **Role:** STUDENT
- **Quyền:** Học viên thông thường

### 5. Test Student
- **Username:** `test_student`
- **Password:** `password` ⭐ **TÀI KHOẢN MỚI**
- **Role:** STUDENT
- **Quyền:** Học viên thông thường

## Hướng Dẫn Sử Dụng

1. **Truy cập:** http://localhost:8080/login
2. **Chọn tài khoản** từ danh sách trên
3. **Nhập username và password** chính xác
4. **Nhấn Login** để đăng nhập

## Lưu Ý Quan Trọng

- ✅ Tất cả tài khoản đều đã được **xác thực email**
- ✅ Tất cả tài khoản đều **active** và sẵn sàng sử dụng
- ✅ Mật khẩu đã được **cập nhật** để đảm bảo hoạt động
- 🔄 Nếu gặp lỗi, hãy **khởi động lại ứng dụng** để áp dụng thay đổi

## Test Đăng Nhập

### Test với demo_student:
```
Username: demo_student
Password: 123456
```

### Test với test_student:
```
Username: test_student
Password: password
```

## Xử Lý Lỗi

Nếu vẫn gặp lỗi đăng nhập:
1. Kiểm tra log ứng dụng
2. Đảm bảo database đã được khởi tạo
3. Khởi động lại ứng dụng
4. Xóa cache browser nếu cần 