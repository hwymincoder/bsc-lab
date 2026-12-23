# bsc-lab-test

Kiểm thử ngoài unit test.

## Thành phần

- Test API, E2E, hồi quy
- Kịch bản test tải
- Dữ liệu test giả lập (không dùng dữ liệu khách hàng thật)

## Vai trò sử dụng

QC; BA và ĐVNV tham khảo

## Trạng thái

Mới có khung thư mục, chưa có test nào.

## Kiến trúc

```text
bsc-lab-test/
  api/            test API, chia theo nghiệp vụ
  e2e/            test trên trình duyệt, chia theo luồng người dùng
  load/           kịch bản test tải
  data/           dữ liệu giả lập dùng chung cho các test
  environments/   địa chỉ của từng môi trường, không chứa mật khẩu
```

| Loại test | Đi vào hệ thống từ đâu | Pha dùng (SDLC tr.4) |
|---|---|---|
| API | Kong | 5. SIT |
| E2E | Shell, như người dùng thật | 5. SIT, 6. UAT |
| Hồi quy | Chọn lại từ test API và E2E | 5. SIT, 6. UAT, 8. PreProd |
| Test tải | Kong | 7. Nghiệm thu kỹ thuật |

## Quy tắc

- Unit test nằm trong `bsc-lab-be` và `bsc-lab-fe`, không đặt ở đây.
- Test chỉ đi qua Kong hoặc giao diện, không gọi thẳng service hay database.
- Test hồi quy là nhãn gắn vào test có sẵn, không có thư mục riêng.
- Cùng một test chạy được ở mọi môi trường. Phần khác nhau chỉ nằm trong `environments/`.
- Dữ liệu trong `data/` là dữ liệu giả. Không dùng dữ liệu thật khi chưa che giấu (Thông tư 09/2020/TT-NHNN, Điều 40.2).
- Mật khẩu lấy từ biến môi trường hoặc biến bí mật của GitLab.
- Báo cáo kết quả không đưa vào repo.

## Chưa chốt

- Công cụ cho test API, E2E và test tải. Tài liệu của BSC không ghi.

## Tham khảo

Đây là khung đề xuất, không phải chuẩn chính thức của ngành ngân hàng.

- [Mojaloop](https://github.com/mojaloop/testing-toolkit-test-cases), nền tảng thanh toán mã nguồn mở: repo test riêng, có thư mục `environments/`.
- [Apache Fineract](https://github.com/apache/fineract/tree/develop/fineract-e2e-tests-runner), phần mềm core banking: test E2E tách khỏi mã chính, chia theo nghiệp vụ.
