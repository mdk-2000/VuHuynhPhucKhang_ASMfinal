# Báo cáo kiểm thử Clinic Schedule Mini

Chạy với Java 17, Maven 3.9.16 và Chrome Headless 159.0.8154.107 trên Windows ngày 16/12/2026. Báo cáo phân biệt số ca thiết kế và số lượt thực thi, vì các hàm JUnit tham số hóa chạy nhiều bộ dữ liệu.

| Bộ kiểm thử | Ca thiết kế | Lượt chạy | Pass | Fail | Error / Skip |
| :--- | ---: | ---: | ---: | ---: | :--- |
| JUnit 5 | 12 | 51 | 50 | 1 | 0 / 0 |
| TestNG đầy đủ | 10 | 10 | 9 | 1 | 0 / 0 |
| Selenium POM | 8 | 8 | 7 | 1 | 0 / 0 |
| **Tổng** | **30** | **69** | **66** | **3** | **0 / 0** |

Smoke chạy riêng đạt 4/4 Pass, gồm `TC_NG_01`, `TC_NG_02`, `TC_NG_05` và `TC_NG_08`. Các ca này đã tính trong 10 ca TestNG đầy đủ.

## Bảng trình bày trước giảng viên

| Báo cáo / Trình bày | JUnit | TestNG | Selenium |
| :--- | :--- | :--- | :--- |
| Test case | `TC_JU_01–12`. Xác thực, tạo dịch vụ, biên định mức và phí, số lượt và ưu đãi. | `TC_NG_01–10`. 4 smoke và 6 regression. | `TC_SE_01–08`. Đăng nhập, đăng ký và dịch vụ. |
| Các class đã code | `AuthServiceTest`, `ClinicServiceTest`, `BillingServiceTest`. | `LoginServletTestNG`, `RegisterServletTestNG`, `LogoutServletTestNG`, `ServiceServletTestNG`, `testng.xml`. | `LoginPage`, `RegisterPage`, `ServicesPage` và ba lớp `*SeleniumTest`. |
| Kết quả và báo cáo | `mvn test -Pjunit`. XML và txt trong `target/surefire-reports/junit/`. | `mvn test -Ptestng`. HTML trong `target/surefire-reports/testng/`. Smoke có thư mục `testng-smoke/` riêng. | `mvn test -Pselenium "-Dheadless=true"`. Surefire trong `target/surefire-reports/selenium/`, Extent HTML tại `target/extent-reports/selenium-report.html` và ảnh trong `target/screenshots/`. |

## Lỗi xác nhận

| Lỗi | Mã ca và quy tắc | Mong đợi | Thực tế và nguyên nhân trong DEV |
| :--- | :--- | :--- | :--- |
| BUG-01 | `TC_JU_11` · `BR-BILL-03` | 340.000 × 3 = 1.020.000, giảm gói 10% còn 918.000. BHYT20 không áp dụng vì số tiền sau giảm gói dưới 1.000.000. | Hàm trả 734.400 vì xét ngưỡng trên `subtotal` và giảm thêm 20%. |
| BUG-02 | `TC_NG_10` · `BR-SVC-01` | Mock request POST không có phiên phải được chuyển về đăng nhập trước mọi tương tác với `ClinicService`. | Không redirect và có tương tác với service giả lập. `doPost()` thiếu kiểm tra phiên như `doGet()`. |
| BUG-03 | `TC_SE_06` · `BR-SVC-07` | Lưu tên mới vào bản ghi đang sửa, giữ ID và mã. | Form báo trùng mã, tên cũ vẫn còn. JSP gửi trường `serviceId` trong khi Servlet đọc `id`. Ảnh `editsExistingService-failure.png` ghi lại lỗi. |

## Chạy lại

Để chạy web theo [README gốc](../README.md), mở `src/main/java/com/demo/AppServer.java` trong Antigravity và chạy hàm `main` nếu Tomcat báo thiếu `JspServlet` với `mvn compile exec:java`. Khi trang `http://localhost:8080/login` tải được, chạy các lệnh kiểm thử sau.

```powershell
mvn test -Pjunit
mvn test -Ptestng
mvn test -Ptestng "-Dgroups=smoke"
mvn test -Pselenium "-Dheadless=true"
```

Maven trả lỗi với ba bộ đầy đủ vì mỗi bộ có một lỗi DEV được xác nhận. Workflow chạy smoke khi push hoặc pull request. Khi chạy workflow thủ công, có thể chọn JUnit, TestNG đầy đủ hoặc Selenium. Actions giữ nguyên kết quả Maven và tải lên báo cáo kể cả khi bộ kiểm thử thất bại.

Với Selenium, workflow khởi chạy `AppServer` chạy nền, đợi trang đăng nhập sẵn sàng rồi chạy Chrome Headless. Artifact `clinic-selenium-report` chứa Surefire, báo cáo Extent, ảnh chụp và log máy chủ. Giải nén toàn bộ artifact để mở `extent-reports/selenium-report.html` cùng các ảnh được liên kết trong báo cáo.
