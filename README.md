# OneShop - Website bán mỹ phẩm

## Mô tả dự án

OneShop là một website bán mỹ phẩm được xây dựng bằng Spring Boot với kiến trúc MVC, sử dụng các công nghệ hiện đại như Thymeleaf, Bootstrap, JPA, SQL Server, Sitemesh và JWT.

## Công nghệ sử dụng

- **Backend**: Spring Boot 2.7.18
- **Frontend**: Thymeleaf + Bootstrap 5.3.2
- **Database**: SQL Server
- **ORM**: JPA/Hibernate
- **Security**: Spring Security + JWT
- **Layout**: Sitemesh Decorator
- **Build Tool**: Maven
- **Packaging**: WAR

## Cấu trúc dự án

```
OneShop/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── oneshop/
│   │   │           ├── OneShopApplication.java
│   │   │           ├── config/
│   │   │           │   ├── WebConfig.java
│   │   │           │   ├── SitemeshConfig.java
│   │   │           │   └── JwtConfig.java
│   │   │           ├── controller/
│   │   │           │   ├── HomeController.java
│   │   │           │   ├── ProductController.java
│   │   │           │   ├── AuthController.java
│   │   │           │   └── AdminController.java
│   │   │           ├── model/
│   │   │           │   ├── User.java
│   │   │           │   ├── Category.java
│   │   │           │   ├── Product.java
│   │   │           │   ├── Order.java
│   │   │           │   └── OrderItem.java
│   │   │           ├── repository/
│   │   │           │   ├── UserRepository.java
│   │   │           │   ├── CategoryRepository.java
│   │   │           │   ├── ProductRepository.java
│   │   │           │   ├── OrderRepository.java
│   │   │           │   └── OrderItemRepository.java
│   │   │           ├── service/
│   │   │           │   ├── UserService.java
│   │   │           │   ├── CategoryService.java
│   │   │           │   ├── ProductService.java
│   │   │           │   └── OrderService.java
│   │   │           └── security/
│   │   │               ├── SecurityConfig.java
│   │   │               ├── CustomUserDetailsService.java
│   │   │               ├── CustomUserPrincipal.java
│   │   │               └── jwt/
│   │   │                   ├── JwtAuthenticationEntryPoint.java
│   │   │                   ├── JwtAuthenticationFilter.java
│   │   │                   └── JwtAuthenticationProvider.java
│   │   ├── resources/
│   │   │   ├── application.properties
│   │   │   ├── static/
│   │   │   │   ├── css/
│   │   │   │   │   └── style.css
│   │   │   │   ├── js/
│   │   │   │   │   └── main.js
│   │   │   │   └── images/
│   │   │   └── templates/
│   │   │       ├── decorators/
│   │   │       │   └── main.html
│   │   │       ├── home.html
│   │   │       ├── auth/
│   │   │       │   ├── login.html
│   │   │       │   └── register.html
│   │   │       └── products/
│   │   │           └── list.html
│   │   └── webapp/
│   │       └── WEB-INF/
│   │           └── decorators.xml
│   └── test/
│       └── java/
│           └── com/
│               └── oneshop/
├── pom.xml
└── README.md
```

## Tính năng chính

### Cho khách hàng:

- Xem danh sách sản phẩm theo danh mục
- Tìm kiếm sản phẩm
- Xem chi tiết sản phẩm
- Đăng ký/Đăng nhập tài khoản
- Quản lý thông tin cá nhân
- Đặt hàng và theo dõi đơn hàng

### Cho quản trị viên:

- Quản lý sản phẩm (CRUD)
- Quản lý danh mục (CRUD)
- Quản lý người dùng
- Quản lý đơn hàng
- Thống kê doanh thu

## Cài đặt và chạy dự án

### Yêu cầu hệ thống:

- Java 8+
- Maven 3.6+
- SQL Server
- IDE (Eclipse, IntelliJ IDEA, VS Code)

### Các bước cài đặt:

1. **Clone repository:**

   ```bash
   git clone <repository-url>
   cd OneShop
   ```

2. **Cấu hình database:**

   - Tạo database `OneShopDB` trong SQL Server
   - Cập nhật thông tin kết nối trong `src/main/resources/application.properties`

3. **Cấu hình application.properties:**

   ```properties
   spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=OneShopDB;encrypt=false;trustServerCertificate=true
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

4. **Build và chạy:**

   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

5. **Truy cập ứng dụng:**
   - URL: http://localhost:8080/oneshop
   - Admin: http://localhost:8080/oneshop/admin

## Cấu hình JWT

Dự án sử dụng JWT để xác thực và phân quyền:

- Secret key được cấu hình trong `application.properties`
- Token được lưu trong cookie
- Thời gian hết hạn: 24 giờ

## Cấu trúc Database

### Các bảng chính:

- `users`: Thông tin người dùng
- `categories`: Danh mục sản phẩm
- `products`: Sản phẩm
- `orders`: Đơn hàng
- `order_items`: Chi tiết đơn hàng

## API Endpoints

### Public APIs:

- `GET /` - Trang chủ
- `GET /products` - Danh sách sản phẩm
- `GET /products/{id}` - Chi tiết sản phẩm
- `GET /auth/login` - Trang đăng nhập
- `POST /auth/login` - Xử lý đăng nhập

### Admin APIs:

- `GET /admin/dashboard` - Dashboard admin
- `GET /admin/products` - Quản lý sản phẩm
- `GET /admin/categories` - Quản lý danh mục
- `GET /admin/users` - Quản lý người dùng

## Bảo mật

- Sử dụng Spring Security với JWT
- Mã hóa password bằng BCrypt
- Phân quyền theo role (ADMIN, MANAGER, CUSTOMER)
- CSRF protection
- XSS protection

## Deployment

Dự án được đóng gói dưới dạng WAR file có thể deploy lên các server như Tomcat, WildFly, etc.

```bash
mvn clean package
```

File WAR sẽ được tạo trong thư mục `target/oneshop-1.0.0.war`

## Đóng góp

1. Fork repository
2. Tạo feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Tạo Pull Request

## License

Distributed under the MIT License. See `LICENSE` for more information.

## Liên hệ

- Email: info@oneshop.com
- Website: https://oneshop.com

## Changelog

### Version 1.0.0

- Initial release
- Basic CRUD operations
- JWT authentication
- Responsive design
- Admin panel

