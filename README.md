# 📸 Image Upload Application

Ứng dụng web đơn giản để upload, xem và quản lý ảnh sử dụng Spring Boot và HTML5.

## 📋 Yêu cầu

- **Java 17** trở lên
- **Maven 3.6** trở lên
- **Git** (tùy chọn)

## 🚀 Hướng dẫn cài đặt và chạy

### 1. Cài đặt Java

Kiểm tra Java đã cài đặt chưa:
```bash
java -version
```

Nếu chưa cài đặt, tải từ: https://www.oracle.com/java/technologies/downloads/

### 2. Cài đặt Maven

Kiểm tra Maven đã cài đặt chưa:
```bash
mvn -version
```

Nếu chưa cài đặt, tải từ: https://maven.apache.org/download.cgi

### 3. Chạy ứng dụng

Mở terminal/PowerShell trong thư mục project (`ImageUploadApp`) và chạy:

```bash
mvn clean install
mvn spring-boot:run
```

Hoặc chỉ cần:
```bash
mvn spring-boot:run
```

### 4. Truy cập ứng dụng

Sau khi ứng dụng khởi động, mở trình duyệt web và truy cập:
```
http://localhost:8080
```

## 📁 Cấu trúc thư mục

```
ImageUploadApp/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/app/
│       │       ├── ImageUploadApplication.java      # Main class
│       │       └── FileUploadController.java        # Controller xử lý upload
│       └── resources/
│           ├── templates/
│           │   └── index.html                       # Trang web chính
│           ├── static/
│           │   └── uploads/                         # Thư mục lưu ảnh upload
│           └── application.properties              # Cấu hình ứng dụng
├── pom.xml                                          # Maven configuration
└── README.md                                        # File hướng dẫn này
```

## ✨ Các tính năng

### ✅ Hiện có:
- **Upload ảnh** - Chọn hoặc kéo thả ảnh từ máy tính
- **Xem ảnh** - Hiển thị danh sách ảnh đã upload dưới dạng grid
- **Xóa ảnh** - Xóa ảnh khỏi thư mục
- **Responsive Design** - Giao diện thân thiện trên mobile, tablet, desktop
- **Drag & Drop** - Kéo thả ảnh để upload
- **Thông báo** - Hiển thị thông báo thành công/lỗi

### 🎯 Định dạng ảnh hỗ trợ:
- JPG/JPEG
- PNG
- GIF
- WebP

## ⚙️ Cấu hình

Bạn có thể sửa các cấu hình trong file `application.properties`:

- **Server Port**: Thay đổi `server.port` (mặc định: 8080)
- **Upload Size**: Thay đổi kích thước tối đa upload:
  - `spring.servlet.multipart.max-file-size` (mặc định: 50MB)
  - `spring.servlet.multipart.max-request-size` (mặc định: 50MB)
- **Upload Directory**: Thay đổi đường dẫn lưu ảnh trong `file.upload-dir`

## 📝 Các API Endpoints

| Phương thức | Endpoint | Mô tả |
|-------------|----------|-------|
| GET | `/` | Hiển thị trang upload |
| POST | `/upload` | Upload ảnh |
| POST | `/delete/{filename}` | Xóa ảnh |

## 🐛 Xử lý sự cố

### Lỗi: "Maven command not found"
**Giải pháp**: Thêm Maven vào biến môi trường PATH hoặc sử dụng đường dẫn đầy đủ đến Maven

### Lỗi: "Port 8080 already in use"
**Giải pháp**: Thay đổi port trong `application.properties`:
```properties
server.port=8090
```

### Lỗi: "Upload failed"
**Giải pháp**: 
- Kiểm tra quyền truy cập thư mục `uploads`
- Kiểm tra dung lượng ổ đĩa
- Kiểm tra kích thước file (không vượt quá 50MB mặc định)

## 🔒 Bảo mật

⚠️ **Lưu ý**: Ứng dụng này chỉ là mẫu học tập. Để sử dụng trong production, cần:
- Xác thực người dùng (Authentication)
- Phân quyền truy cập (Authorization)
- Kiểm tra an toàn file upload (virus scan, file type validation)
- HTTPS encryption
- Input validation
- Lưu trữ an toàn (Database, Cloud Storage)

## 📚 Tài liệu tham khảo

- Spring Boot: https://spring.io/projects/spring-boot
- Thymeleaf: https://www.thymeleaf.org/
- Maven: https://maven.apache.org/

## 📄 License

MIT License

## 📞 Hỗ trợ

Nếu gặp vấn đề, vui lòng:
1. Kiểm tra lại các bước cài đặt
2. Đọc lại phần "Xử lý sự cố"
3. Kiểm tra các logs của ứng dụng

---
Happy Uploading! 🎉
