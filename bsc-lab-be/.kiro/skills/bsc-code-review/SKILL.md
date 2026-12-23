---
name: bsc-code-review
description: Review mã nguồn BSC Lab trước khi tạo merge request, gồm đúng nghiệp vụ, khớp hợp đồng API, unit test và checklist bảo mật. Dùng khi người dùng yêu cầu review code, kiểm tra thay đổi, soát lỗi bảo mật hoặc chuẩn bị merge request.
---

# Review mã BSC Lab

Chỉ đọc và báo cáo. Không sửa mã, không commit, không push trong lúc review.

## Các bước

1. **Xác định phạm vi.** Người dùng nêu file hoặc nhánh nào thì review đúng phần đó. Không nêu thì lấy thay đổi chưa commit: chạy `git status --short` và `git diff HEAD`, đọc thêm các file mới mà git chưa theo dõi vì `git diff` không hiện chúng. Nếu không còn thay đổi nào thì so nhánh hiện tại với nhánh chính.
2. **Đọc phần liên quan.** Đọc trọn file có thay đổi, nơi gọi nó, test của nó và `contracts/openapi/collection-api.yaml`.
3. **Kiểm tra** theo các mục dưới đây và theo `references/security-checklist.md`.
4. **Tìm bằng chứng cho từng lỗi.** Chỉ ra được đầu vào nào đi qua dòng nào và cho kết quả sai gì. Không chỉ ra được thì đưa xuống phần "Cần xác nhận".
5. **Viết kết quả** theo mẫu ở cuối file.

## Cần kiểm tra

**Nghiệp vụ**
- Thay đổi làm đúng yêu cầu được giao, đủ cả trường hợp lỗi.
- Hồ sơ đã kết thúc chỉ xem được, không ghi thêm được (BR-04-02, RSD tr.18).
- Ghi vào hồ sơ phải so phiên bản hồ sơ. Lệch thì trả 409, không ghi đè (BR-16-05, RSD tr.36).

**Hợp đồng API**
- Đường dẫn, tên trường, kiểu, trường bắt buộc, giá trị danh mục và mã lỗi giống nhau ở ba nơi: `contracts/openapi/collection-api.yaml`, các lớp trong `model/request`, `model/response`, `enums` của backend, và `libs/collection/shared-data` của `bsc-lab-fe` nếu repo đó đang mở.

**Cách chia mã**
- Controller chỉ nhận yêu cầu và gọi service. Quy tắc nghiệp vụ nằm ở `service/impl` và `validator`. Truy vấn nằm ở `repository`.
- Entity không trả thẳng ra API mà đi qua `model/mapper`.
- Script database đã chạy thì không sửa. Thay đổi bảng bằng file `V<số tiếp theo>__<mô tả>.sql` mới.

**Unit test**
- Mỗi quy tắc nghiệp vụ mới có test cho trường hợp đúng, trường hợp sai và giá trị ở biên.
- Không có test bị xóa, bị bỏ qua hoặc bị nới điều kiện để cho qua.

## Mức độ

| Mức độ | Khi nào | Merge |
|---|---|---|
| Nghiêm trọng | Lộ dữ liệu khách hàng, truy cập vượt quyền, mất hoặc sai dữ liệu | Phải sửa trước |
| Cao | Chức năng sai yêu cầu hoặc lệch hợp đồng API | Phải sửa trước |
| Trung bình | Thiếu test cho quy tắc nghiệp vụ, thiếu xử lý một trường hợp lỗi ít gặp | Nên sửa trước |
| Thấp | Khó đọc, đặt tên chưa rõ, mã lặp | Sửa sau được |

## Mẫu kết quả

```markdown
**Kết luận:** Đạt, hoặc Cần sửa trước khi merge. Nêu số lỗi theo từng mức độ.

| Mức độ | File | Dòng | Vấn đề | Đề xuất sửa |
|---|---|---|---|---|

**Checklist bảo mật**

| Mục | Kết quả | Căn cứ |
|---|---|---|

**Cần xác nhận:** các điểm chưa đủ căn cứ để kết luận, mỗi điểm một dòng.
```

- Xếp lỗi nặng lên trước. Mỗi dòng một lỗi, ghi đường dẫn từ gốc repo và số dòng trong bản hiện tại.
- Cột "Vấn đề" nêu hậu quả cụ thể, cột "Đề xuất sửa" nêu cách sửa làm được ngay.
- Checklist bảo mật ghi đủ mọi mục với kết quả Đạt, Không đạt hoặc Không liên quan. Cột "Căn cứ" ghi file và dòng đã đọc.
- Không có lỗi thì nói rõ là không tìm thấy lỗi và đã kiểm tra những gì.
- Không chép mật khẩu, token hay dữ liệu khách hàng vào kết quả, chỉ nêu file và dòng.
