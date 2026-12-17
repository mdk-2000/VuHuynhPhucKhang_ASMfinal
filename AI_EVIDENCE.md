# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan ngắn gọn (Y2)

- **Mục tiêu.** Kiểm tra xác thực, quản lý dịch vụ khám và tính viện phí theo [BUSINESS_RULES.md](BUSINESS_RULES.md). Ghi lại kết quả thực tế và bằng chứng của từng lỗi.
- **Phạm vi.** JUnit kiểm tra `AuthService`, `ClinicService` và `BillingService`. TestNG kiểm tra `LoginServlet`, `RegisterServlet`, `LogoutServlet` và `ServiceServlet`. Selenium kiểm tra đăng ký, đăng nhập, thêm, đọc, sửa, xóa và tìm kiếm dịch vụ.
- **Công cụ và môi trường.** Java 17, Maven 3.9.16, JUnit 5, TestNG với Mockito, Selenium WebDriver với Chrome, Embedded Tomcat và GitHub Actions. Báo cáo dùng Surefire, TestNG HTML và Extent HTML.
- **Chiến lược dữ liệu.** Dùng CSV mẫu và reset `DataStore` trước các ca JUnit có ghi dữ liệu. TestNG tạo mới các mock HTTP trước mỗi ca. Selenium chạy với phiên Chrome riêng, sinh email và username mới, dùng mã dịch vụ `DV-` kèm 12 ký tự để chạy lại trên cùng AppServer. Áp dụng phân vùng tương đương, kiểm tra giá trị biên và dữ liệu sai.
- **Tiêu chí Pass/Fail.** Pass khi kết quả thực tế khớp đặc tả. Fail khi hành vi khác kết quả mong đợi, kể cả ca dữ liệu hợp lệ bị từ chối. Với ca nhập sai dữ liệu, test Pass nếu ứng dụng từ chối đúng yêu cầu. Khắc phục lỗi môi trường và chạy lại trước khi ghi nhận lỗi DEV.
- **Tiêu chí hoàn thành.** Có 30 ca thiết kế, gồm 12 JUnit, 10 TestNG với 4 smoke và 8 Selenium. Lưu báo cáo chạy, ảnh chụp và đối chiếu từng lỗi với quy tắc nghiệp vụ. Cấu hình Actions chạy smoke khi push/pull request và upload kết quả.

## Phần 2: Minh chứng 5 giai đoạn sử dụng AI (Y6)

### Giai đoạn 1: Gen AI + RAG thiết kế test case

> nạp business và nạp đúng yêu cầu 1 chx cho 30 testcase thôi cho dễ

AI đọc `README.md` để lấy yêu cầu và truy xuất các mục liên quan trong `BUSINESS_RULES.md` làm ngữ cảnh. Ví dụ, `BR-AUTH-02` cho biên mật khẩu 6–32 ký tự, `BR-BILL-02` cho các phân vùng số lượt và `BR-BILL-03` quy định xét ngưỡng BHYT20 sau khi giảm theo gói. Từng quy tắc được dùng để viết Expected Result trước khi đối chiếu Actual Result. [Đặc tả nghiệp vụ](BUSINESS_RULES.md)

Bộ test được rút còn 30 ca theo yêu cầu. Mã ca `TC_JU_03` kiểm tra biên mật khẩu, `TC_JU_10` kiểm tra các mức giảm theo số lượt và `TC_SE_02` kiểm tra trường hợp mật khẩu sai. [Danh sách test case](testcase.md)

### Giai đoạn 2: Sinh Page Object và Test Script

Yêu cầu công việc được tóm tắt từ đề và lời nhắn “làm hết cho tôi từ a đến z đúng với yêu cầu của bài”. Viết JUnit cho lớp nghiệp vụ, TestNG cho Servlet và Selenium cho các luồng giao diện dựa trên mã nguồn dự án.

- **JUnit và TestNG.** JUnit dùng `@ParameterizedTest` cho nhiều bộ dữ liệu trong cùng ca. TestNG dùng Mockito tạo request, response, session và dispatcher, sau đó kiểm tra Servlet chuyển trang hoặc báo lỗi theo đặc tả. [JUnit](src/test/java/com/demo/junit) · [TestNG](src/test/java/com/demo/testng)
- **Selenium.** AI đối chiếu ID trong JSP để tạo `LoginPage`, `RegisterPage` và `ServicesPage`. Locator và thao tác nằm trong Page Object, còn assertion nằm trong lớp test. Ca sửa và xóa chuẩn bị bản ghi riêng, tránh phụ thuộc thứ tự chạy. [Page Objects](src/test/java/com/demo/selenium/pages) · [Selenium tests](src/test/java/com/demo/selenium/tests)

### Giai đoạn 3: Debug từ stack trace và lỗi chạy

Yêu cầu trong phiên là kiểm tra vì sao lệnh trong đề chạy nhưng trang web chưa mở được. Khi đối chiếu trên source gốc với `mvn compile exec:java`, log Tomcat có đoạn sau.

```text
java.lang.ClassNotFoundException: org.apache.jasper.servlet.JspServlet
    at org.apache.catalina.loader.WebappClassLoaderBase.loadClass(WebappClassLoaderBase.java:1374)
```

Trang đăng nhập trả HTTP 503 dù Tomcat đã báo khởi động. Làm theo lựa chọn thứ hai trong README, chạy trực tiếp `AppServer.main()` trong JVM riêng và xác nhận form đăng nhập trả HTTP 200. [Cách chạy theo đề](README.md)

Một lần chạy riêng nhóm smoke trước khi sửa cho thấy lỗi `this.request is null`. Thêm `@BeforeMethod(alwaysRun = true)` để các mock được khởi tạo khi lọc theo nhóm. Chạy lại smoke có 4 Pass, 0 Fail và báo `BUILD SUCCESS`. [Mã thiết lập mock](src/test/java/com/demo/testng/ServletTestSupport.java) · [Kết quả kiểm thử](docs/TEST_REPORT.md)

### Giai đoạn 4: Sinh và giải thích YAML GitHub Actions

Yêu cầu công việc là rà soát Y5, chạy smoke khi push hoặc pull request, cho phép chạy từng bộ và lưu báo cáo. Workflow chọn nhóm smoke cho lần chạy tự động. Khi chạy thủ công, người dùng có thể chọn JUnit, TestNG hoặc Selenium. Với Selenium, workflow bật AppServer chạy nền, đợi form đăng nhập trả kết quả rồi bật Chrome Headless. Bước upload dùng `if: always()` để lưu Surefire, Extent và ảnh chụp kể cả khi Maven báo Fail. [Workflow GitHub Actions](.github/workflows/test.yml)

Đã kiểm tra YAML bằng `actionlint` và chạy smoke, Selenium trên máy. Selenium xuất Extent cho 8 ca và có liên kết đến 3 ảnh. Trạng thái hiện tại chờ push lên repo nộp bài để xác minh lần chạy và tải Artifacts trên GitHub. [Báo cáo kiểm thử](docs/TEST_REPORT.md)

### Giai đoạn 5: AI Code Review và quyết định tiếp thu

Yêu cầu rà soát là “bạn làm theo giống trong github đi đừng chế cháo gì hết á kiểm tra lại toàn bộ đi”. AI đối chiếu bố cục, mã ca, dữ liệu, kết quả Maven và source gốc. Các quyết định dưới đây đã được áp dụng trong dự án.

| Phát hiện khi review | Quyết định áp dụng | Bằng chứng |
| :--- | :--- | :--- |
| Cột `Quy tắc` trong bảng JUnit lệch mẫu thầy cung cấp. | Đổi thành `Tên Test Case` và điền tên cho 12 ca. Dùng mã BR trong tài liệu phân tích để truy xuất đặc tả. | [Bảng JUnit](testcase.md#2-junit-5-test-cases-authservice-clinicservice-billingservice) |
| Các lần chạy TestNG đầy đủ và smoke cần chứng cứ riêng. | Tách thư mục Surefire theo bộ để mở đúng báo cáo của từng lượt chạy. | [Cấu hình Maven](pom.xml) |
| Ba ca có kết quả khác đặc tả, mỗi bộ phát hiện một lỗi. | Giữ Expected Result theo đặc tả và ghi Fail thực tế cho `TC_JU_11` (BHYT20), `TC_NG_10` (kiểm tra phiên) và `TC_SE_06` (sửa dịch vụ). Workflow giữ kết quả Maven. | [Chi tiết BUG-01, BUG-02, BUG-03](docs/TEST_REPORT.md#lỗi-xác-nhận) |

Kết quả đối soát ở máy local là 30 ca thiết kế, 69 lượt thực thi, 66 Pass và 3 Fail. Smoke chạy riêng 4/4 Pass. [Bảng kết quả và đường dẫn báo cáo](docs/TEST_REPORT.md)
