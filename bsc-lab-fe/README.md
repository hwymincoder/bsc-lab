# bsc-lab-fe

Giao diện Hồ sơ xử lý nợ (Case Workspace).

## Thành phần

- 10 tab nghiệp vụ, header, các form
- Lưu offline khi ghi nhận thực địa
- Unit test frontend

## Vai trò sử dụng

Dev, Dev Lead; UIUX đối chiếu

## Hiện có

Hai màn hình Danh sách hồ sơ nợ và Ghi nhận liên hệ. Các tab còn lại và lưu offline chưa làm.

## Chạy trên máy

Cần Node.js 24.22.3 (thấp nhất là 24.15) và backend đang chạy theo README của `bsc-lab-be`.

```powershell
npm ci
npm start
```

Mở http://localhost:4200. Lệnh `npm start` chạy hai ứng dụng cùng lúc: `shell` ở cổng 4200 và `collection-mfe` ở cổng 4201. API đi từ shell qua Kong ở cổng 8000, khai báo trong `proxy.conf.json`.

## Cây thư mục

```text
apps/
  shell/                   ứng dụng chủ: khung trang, đăng nhập, nạp các remote
  collection-mfe/          remote thu hồi nợ: khai báo đường dẫn của các màn hình
libs/
  collection/              nghiệp vụ thu hồi nợ
    feature-case-list/     màn hình Danh sách hồ sơ nợ
    feature-contact-form/  màn hình Ghi nhận liên hệ
    data-access/           gọi API và xử lý lỗi trả về
    shared-data/           kiểu dữ liệu và nhãn tiếng Việt
    ui/                    nhãn trạng thái, phân trang, tóm tắt hồ sơ
  shared/                  dùng chung cho mọi nghiệp vụ
    feature/auth/          đăng nhập Keycloak và gắn token
    ui/theme.css           màu, cỡ chữ, khoảng cách
```

Quy tắc khi thêm mã:

- Màn hình mới là một thư mục `feature-...` trong nghiệp vụ của nó.
- `feature-...` được dùng `data-access`, `ui` và `shared-data`. `ui` chỉ hiển thị, không gọi API.
- Hai nghiệp vụ không dùng thẳng mã của nhau. Phần dùng chung đưa vào `libs/shared`.
- Chỉ dùng những gì thư viện khai báo trong `index.ts`.

Các quy tắc này đang dựa vào review, chưa có công cụ tự chặn.

Cấu trúc theo [golden-sample-app](https://github.com/Backbase/golden-sample-app) của Backbase, hãng làm nền tảng ngân hàng số. Đây là một mẫu tham khảo, không phải chuẩn chính thức của ngành ngân hàng.

## Unit test và build

```powershell
npm test
npm run build
```

## Dùng với Kiro

`.kiro/steering/angular.md` là chuẩn viết code giao diện, nạp khi làm việc với file của repo này. Đây là đề xuất, chưa được BIDV duyệt.
