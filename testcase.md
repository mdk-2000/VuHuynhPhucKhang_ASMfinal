# Danh sách Test Case — Clinic Schedule Mini (SOF309)

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Ghi chú |
| :--- | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | 12 | Service, phân vùng, giá trị biên và ca dữ liệu sai |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | 10, gồm 4 smoke | Servlet + Mockito |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | 8 | 2 đăng ký, 2 đăng nhập, 4 dịch vụ |
| **Tổng cộng** | **≥ 28** | **30** | Một số ca JUnit chạy nhiều bộ dữ liệu |

AI đọc [BUSINESS_RULES.md](BUSINESS_RULES.md), lấy các quy tắc liên quan làm ngữ cảnh để xác định Expected Result. Ví dụ, `TC_JU_03` kiểm tra biên độ dài mật khẩu, `TC_JU_10` kiểm tra các nhóm số lượt áp dụng mức giảm khác nhau và `TC_SE_02` kiểm tra mật khẩu sai. Actual Result và Pass/Fail lấy từ lần chạy test. [Xem kết quả và bằng chứng](docs/TEST_REPORT.md)

---

## 2. JUnit 5 Test Cases (`AuthService`, `ClinicService`, `BillingService`)
| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập thành công với tài khoản hợp lệ | ` admin ` và mật khẩu demo đúng | Bỏ khoảng trắng quanh tên và trả về admin hoạt động, vai trò ADMIN | Trả về admin hoạt động với vai trò ADMIN | Pass |
| TC_JU_02 | Từ chối đăng nhập tài khoản bị khóa | Tài khoản `locked`, mật khẩu đúng | Ném `IllegalStateException` với thông báo tài khoản bị khóa | Ném đúng ngoại lệ và thông báo khóa | Pass |
| TC_JU_03 | Kiểm tra độ dài và thành phần mật khẩu | Mật khẩu dài 5, 6, 7, 31, 32, 33 và ba bộ sai do khoảng trắng, thiếu số hoặc thiếu chữ | Biên hợp lệ 6–32, từ chối cả ba bộ sai thành phần | 9 bộ cho đúng kết quả hợp lệ hoặc bị từ chối | Pass |
| TC_JU_04 | Đăng ký thành công và chuẩn hóa tên, email | Tên hợp lệ, tên dài 3 và 20 sau trim, email có khoảng trắng hai đầu | Lưu tài khoản `USER` hoạt động với tên và email chuẩn hóa | 3 bộ đều lưu USER hoạt động và chuẩn hóa dữ liệu | Pass |
| TC_JU_05 | Từ chối dữ liệu đăng ký sai hoặc trùng | Tên dài 2/21, trùng tên, trùng email, email sai, xác nhận lệch | Ném `IllegalArgumentException` với lý do tương ứng | Cả 6 bộ ném đúng ngoại lệ theo lý do | Pass |
| TC_JU_06 | Thêm dịch vụ và chuẩn hóa mã, tên, chuyên khoa | Tạo mã ` qa-006 `, tên và khoa có khoảng trắng hai đầu | Chuẩn hóa mã thành `QA-006`, trim tên/khoa, tìm lại được theo ID | Mã QA-006, tên và khoa được chuẩn hóa, tìm lại được bản ghi | Pass |
| TC_JU_07 | Kiểm tra biên định mức lượt khám | Định mức −1, 0, 1, 199, 200, 201 | Chấp nhận 0–200, từ chối −1 và 201 | Chấp nhận 0, 1, 199, 200 và từ chối −1, 201 | Pass |
| TC_JU_08 | Kiểm tra biên phí dịch vụ | Phí −1, 0, 1, 49.999.999, 50.000.000, 50.000.001 | Chấp nhận phí dương đến 50.000.000, từ chối các giá trị ngoài khoảng | Chấp nhận 1, 49.999.999, 50.000.000 và từ chối −1, 0, 50.000.001 | Pass |
| TC_JU_09 | Từ chối phí hoặc số lượt tính viện phí không hợp lệ | Phí −1/0 hoặc số lượt 0/51 | Ném `IllegalArgumentException` cho cả 4 bộ | Cả 4 bộ ném IllegalArgumentException | Pass |
| TC_JU_10 | Tính giảm giá theo số lượt khám | Phí 100.000, số lượt 1, 2, 3, 5, 6, 50, không mã | 100.000, 200.000, 270.000, 450.000, 510.000, 4.250.000 đồng | Cả 6 mức phí cuối đúng theo bảng | Pass |
| TC_JU_11 | Kiểm tra ngưỡng BHYT20 sau khi giảm theo gói | BHYT20, phí × lượt là 499.999×2, 500.000×2, 500.001×2, 340.000×3 | Lần lượt 999.998, 800.000, 800.002, 918.000 đồng | 3 bộ đầu đúng. Bộ 340.000×3 trả 734.400 thay vì 918.000 đồng (BUG-01) | Fail |
| TC_JU_12 | Kiểm tra mức giảm và giới hạn giảm của BHYT20, VIPCARE | BHYT20 ở 2.500.000/4.000.000, VIPCARE ở 100.000/5.000.000, đều 1 lượt | Lần lượt 2.000.000, 3.400.000, 70.000, 3.800.000 đồng | Cả 4 bộ ra đúng số tiền, gồm ca chạm trần giảm | Pass |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ServiceServlet`)
| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | smoke | Mở form đăng nhập | Session null | Forward đến `login.jsp` | Forward login.jsp | Pass |
| TC_NG_02 | smoke | Gửi đăng nhập thành công | Mock xác thực trả admin | Ghi `currentUser` vào session và chuyển tới `/clinic/services` | Lưu currentUser và redirect /clinic/services | Pass |
| TC_NG_03 | regression | Sai thông tin đăng nhập | Mock xác thực trả null | Gán lỗi, forward `login.jsp`, không tạo session | Gán thông báo sai thông tin, forward form, không tạo session | Pass |
| TC_NG_04 | regression | Đăng nhập tài khoản khóa | Mock ném `IllegalStateException` | Báo tài khoản bị khóa, forward `login.jsp`, không tạo session | Gán lỗi tài khoản khóa, forward form, không tạo session | Pass |
| TC_NG_05 | smoke | Gửi form đăng ký hợp lệ | Request đủ trường, service chấp nhận | Gọi register cùng dữ liệu và chuyển tới `/clinic/login?registered=true` | Gọi đăng ký với đủ dữ liệu và redirect về login?registered=true | Pass |
| TC_NG_06 | regression | Gửi form đăng ký xác nhận sai | Mock register ném `IllegalArgumentException` | Gán lỗi, forward `register.jsp`, không redirect | Gán lỗi xác nhận, forward register.jsp | Pass |
| TC_NG_07 | regression | Đăng xuất | Mock có session hiện tại | Hủy session và chuyển tới `/clinic/login` | Hủy phiên và redirect /clinic/login | Pass |
| TC_NG_08 | smoke | Mở danh sách có phiên hợp lệ | Mock session chứa `currentUser` | Gán danh sách vào request rồi forward `services.jsp` | Đưa danh sách vào request và forward services.jsp | Pass |
| TC_NG_09 | regression | Mở danh sách khi chưa đăng nhập | Mock session null | Chuyển tới `/clinic/login`, không gọi service | Redirect /clinic/login, không gọi service | Pass |
| TC_NG_10 | regression | Kiểm tra guard của POST dịch vụ | Mock Servlet request không có phiên, service giả lập | Chuyển tới `/clinic/login`, không gọi service | Không redirect về login và có tương tác với service giả lập (BUG-02) | Fail |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `services.jsp`)
| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng nhập thành công | Nhập tài khoản admin mẫu hợp lệ, bấm Đăng nhập | Đến `/services`, hiện lời chào admin | Mở /services và hiện Xin chào, admin | Pass |
| TC_SE_02 | Sai mật khẩu | Nhập admin và mật khẩu sai | Ở `/login`, hiện thông báo sai thông tin | Ở /login, hiện thông báo sai tên hoặc mật khẩu | Pass |
| TC_SE_03 | Đăng ký và đăng nhập | Tạo username/email duy nhất, gửi form, đăng nhập bằng tài khoản mới | Báo đăng ký thành công và tài khoản mới mở được danh sách | Đăng ký thành công và thấy lời chào của tài khoản vừa tạo | Pass |
| TC_SE_04 | Xác nhận mật khẩu sai | Điền thông tin hợp lệ, nhập xác nhận khác mật khẩu | Ở `/register`, báo xác nhận không khớp | Ở /register, hiện lỗi xác nhận không khớp | Pass |
| TC_SE_05 | Thêm và đọc dịch vụ | Đăng nhập, thêm mã duy nhất với phí 125.000, định mức 10 | Báo thêm thành công và hiển thị đúng dữ liệu trong bảng | Thêm thành công, bảng hiện đúng tên, phí, định mức và khoa | Pass |
| TC_SE_06 | Cập nhật dịch vụ | Thêm mã riêng, bấm Sửa, kiểm tra ID trong form, đổi tên và lưu | Báo cập nhật thành công, đúng ID và mã cũ, tên hiển thị mới | Form nhận đúng ID. Khi lưu, báo trùng mã và tên dòng vẫn là Khám QA (BUG-03) | Fail |
| TC_SE_07 | Xóa dịch vụ | Thêm mã riêng, bấm Xóa của dòng vừa thêm | Báo xóa thành công, dòng tương ứng biến mất | Báo xóa thành công, mã thử nghiệm biến mất | Pass |
| TC_SE_08 | Tìm kiếm | Trên danh sách, nhập `dv-005` và tìm | Chỉ hiện mã `DV-005`, định mức 0 | Chỉ hiện DV-005 với định mức 0 | Pass |
