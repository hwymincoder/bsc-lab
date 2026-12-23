# Checklist bảo mật

Dựa trên RSD Hồ sơ xử lý nợ và các lỗi thường gặp theo OWASP Top 10. Kiểm tra từng mục với phần mã đang review.

1. **Phạm vi hồ sơ.** API đọc hoặc ghi dữ liệu của một hồ sơ phải lấy hồ sơ qua `CaseFileService.getInScope`. API trả danh sách phải lọc phạm vi ngay trong câu truy vấn, cùng điều kiện với `CurrentUser.canAccess`. Truy cập ngoài phạm vi bị từ chối và có log cảnh báo (BR-01-01, RSD tr.14).
2. **Nguồn thông tin người dùng.** Tên đăng nhập, vai trò, đơn vị, người ghi nhận và thời điểm ghi nhận lấy từ token và đồng hồ máy chủ, không nhận từ client.
3. **Đường dẫn được mở.** `SecurityConfig` giữ mặc định từ chối, không thêm `permitAll` cho API nghiệp vụ. `kong/kong.yml` chỉ mở đúng các đường dẫn `/api/v1/...` cần dùng, không mở `/actuator`.
4. **Kiểm tra dữ liệu vào ở backend.** Độ dài, định dạng, giá trị danh mục và ngày giờ đều được backend kiểm tra. Kiểm tra trên màn hình không thay được phần này.
5. **Truy vấn có tham số.** Không ghép chuỗi vào JPQL hoặc SQL. Ký tự `%` và `_` trong từ khóa tìm kiếm được xử lý như ký tự thường.
6. **Dữ liệu cá nhân của khách hàng** (BR-08-01, RSD tr.23). Tên, CIF, số điện thoại và nội dung liên hệ không nằm trong log hay lời nhắn lỗi. Log chỉ ghi mã hồ sơ, mã tác nghiệp và tên đăng nhập. API chỉ trả các trường màn hình cần dùng.
7. **Lỗi trả về.** Không lộ stack trace, câu SQL, tên bảng hay tên lớp. Lỗi đi qua `GlobalExceptionHandler`.
8. **Mật khẩu, token và khóa.** Không nằm trong mã nguồn, cấu hình, test hay log. Giá trị thật chỉ ở `.env`, file này không được commit.
9. **Frontend.** Token chỉ gắn cho địa chỉ bắt đầu bằng `/api/` và không lưu vào `localStorage`. Không dùng `innerHTML` hay `bypassSecurityTrust...` với dữ liệu nhận được. Không in dữ liệu khách hàng ra console.
10. **Thư viện mới.** Có lý do cần thêm và phiên bản cố định. Ghi tên và phiên bản vào "Cần xác nhận" để người duyệt tra lỗ hổng đã công bố.
