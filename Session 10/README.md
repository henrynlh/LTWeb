# Session 10 — Chapter 12: JDBC

Hai bài mẫu `ch12sqlGateway` và `ch12email` của Murach, gộp trong một web app.

- `/sqlGateway` chạy SQL và hiển thị bảng bằng `ResultSetMetaData` (slide 21–22).
- `/emailList` kiểm tra email trùng và đăng ký bằng `PreparedStatement` (slide 39).

## Chạy bằng IntelliJ và Tomcat 11

1. Chạy `sql/setup.sql` trong PostgreSQL để tạo schema `session10`, bảng `"User"` và một người dùng mẫu. Bảng của các bài khác giữ nguyên.
2. Tạo cấu hình Tomcat cho thư mục `Session 10`. Dùng JDK 17 trở lên, Servlet API của Tomcat 11 và đặt output Java vào `WEB-INF/classes`. Nếu đã có cấu hình `Session 10 - Tomcat` trong LTWeb, có thể dùng lại.
3. Điền `DB_URL`, `DB_USER` và `DB_PASSWORD` trong Environment variables của cấu hình chạy. Ví dụ URL local: `jdbc:postgresql://localhost:5432/<DATABASE>?currentSchema=session10`. Khi chạy trên máy mà kết nối Render, dùng hostname External và `sslmode=require`.
4. Thêm VM option `-Dorg.apache.tomcat.util.digester.PROPERTY_SOURCE=org.apache.tomcat.util.digester.EnvironmentPropertySource` để Tomcat đọc biến môi trường trong `context.xml`.

## Deploy lên Render

Tạo Web Service chạy Docker. Chọn branch `main`, region `Singapore`, Root Directory `Session 10` và Dockerfile Path `./Dockerfile`.

Email List dùng PostgreSQL qua các biến:

```text
DB_URL=jdbc:postgresql://<INTERNAL_HOST>:5432/<DATABASE>?currentSchema=session10&sslmode=require
DB_USER=<USERNAME>
DB_PASSWORD=<PASSWORD>
```

Để người khác chạy SQL trên Render, dùng **một PostgreSQL riêng cho dữ liệu thực hành**, điền kết nối qua `SQL_GATEWAY_DB_URL`, `SQL_GATEWAY_DB_USER` và `SQL_GATEWAY_DB_PASSWORD`. Chạy `sql/setup.sql` ở database thực hành đó. Dùng tài khoản thực hành riêng, chỉ cấp quyền đọc và sửa dữ liệu mẫu trong schema `session10`. Các thao tác trong SQL Gateway tác động đến database thực hành. Điền mật khẩu trong Environment của Render.

Sau khi deploy, mở `/emailList` để thử đăng ký và `/sqlGateway` để chạy ví dụ trong `sql/examples.sql`.

## Nguồn

- Chapter 12 slides.pptx, slide 21–31 (SQL Gateway) và 34–53 (connection pool và Email List).
- `servlet_and_jsp/netbeans/book_apps/ch12sqlGateway` và `ch12email`.
- *Murach's Java Servlets and JSP*, ấn bản 3, chương 12.
