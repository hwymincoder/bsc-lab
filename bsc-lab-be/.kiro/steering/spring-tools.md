---
inclusion: fileMatch
fileMatchPattern: "**/*.{java,yml,yaml,properties,xml,factories}"
---

# Tra cứu Spring Tools khi sửa backend

MCP server `spring-tools` đọc mã và cấu hình thật của dự án. Muốn biết có bean nào, endpoint nào, lỗi cấu hình nào thì hỏi server, không đoán theo tên lớp.

## Trước khi sửa

1. Luôn gọi `getProjectList` trước để lấy đúng `projectName`. Danh sách rỗng nghĩa là server còn đang đọc Maven, chờ rồi thử lại.
2. Dùng skill `validate` hoặc tool `getProjectDiagnostics` để biết lỗi hiện có. Lỗi có từ trước thì chỉ nêu trong báo cáo, không tự sửa khi chưa được yêu cầu.

## Khi đổi endpoint hoặc bean

- **Đổi controller hoặc endpoint:** dùng skill `endpoints` hoặc tool `findRequestMappingsByMethod`.
- **Đổi, xóa hoặc đổi tên bean, service:** dùng skill `beans` hoặc tool `getBeanUsageInfo`. Tên bean là tên lớp cài đặt viết thường chữ đầu: `contactServiceImpl`, không phải `contactService`.
- `injectionPoints` trống chưa chắc là không ai dùng, ví dụ controller do Spring gọi. Tìm lại trong mã trước khi xóa.

## Khi sửa lỗi có mã chẩn đoán

Dùng skill `quickfix`, làm theo playbook `tools/spring-tools/explanations/<MÃ LỖI>.md`.

## Sau khi sửa

1. Chờ vài giây cho server tự lập chỉ mục lại, rồi gọi lại `getProjectDiagnostics`. Kết quả vẫn cũ thì dùng skill `refresh`.
2. Còn lỗi do mình gây ra thì sửa tiếp.

## Khi báo cáo

- Tách rõ phát hiện nào do Spring Tools trả về (ghi tên tool, mã lỗi), phát hiện nào do tự đọc mã.
- Số dòng Spring Tools trả về đếm từ 0, cộng thêm 1 khi ghi cho người đọc.
- Không gọi được server thì nói rõ là chưa tra cứu được.

## Trước khi tạo merge request

Chạy cả skill `spring-review` và skill `bsc-code-review`. Spring Tools không thay thế unit test (hook có sẵn) hay review nghiệp vụ.
