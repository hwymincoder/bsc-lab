# bsc-lab-be

Nghiệp vụ và API của Hồ sơ xử lý nợ (Case Workspace).

## Thành phần

- Nghiệp vụ theo các chức năng CW-01..CW-29
- Script database, đặc tả API
- Unit test backend

## Vai trò sử dụng

Dev, Dev Lead

## Hiện có

Danh sách hồ sơ nợ và form Ghi nhận liên hệ (một phần của CW-16), chạy với dữ liệu giả.

Chưa có so với RSD:

- Nút Hủy trên form (BR-04-03, tr.18), kiểm tra số điện thoại, hẹn trả nợ.
- Vai trò khác ngoài cán bộ thu hồi nợ và lãnh đạo phòng.
- IP, thiết bị và tab trong nhật ký mở hồ sơ (BR-01-03, tr.14).

## Chạy trên máy

Cần JDK 25 và Docker Desktop. Biến `JAVA_HOME` phải trỏ tới JDK 25.

1. Chép `.env.example` thành `.env` rồi đặt ba mật khẩu trong đó.
2. Bật PostgreSQL, Keycloak và Kong:

   ```powershell
   docker compose up -d
   ```

3. Chạy service:

   ```powershell
   cd collection-service
   .\mvnw spring-boot:run
   ```

4. Chạy giao diện theo README của `bsc-lab-fe`, rồi mở http://localhost:4200.

Đăng nhập bằng `canbo.a`, `canbo.b` hoặc `lanhdao.a`, mật khẩu là giá trị `BSC_LAB_USER_PASSWORD` trong `.env`. Cán bộ thấy hồ sơ được giao cho mình, lãnh đạo thấy mọi hồ sơ của phòng.

## Đường đi của một yêu cầu API

```text
Trình duyệt -> shell :4200 -> Kong :8000 -> collection-service :8080 -> PostgreSQL :5432
```

Kong chuyển yêu cầu theo phần đầu của đường dẫn, khai báo trong `kong/kong.yml`:

| Đường dẫn | Service nhận |
|---|---|
| `/api/v1/cases...` | collection-service |

- Đường dẫn không khai báo thì Kong trả 404, ví dụ `/actuator/health`.
- Kong chỉ định tuyến. Token, vai trò và phạm vi hồ sơ do collection-service kiểm tra.
- Trang đăng nhập đi thẳng tới Keycloak ở cổng 8180, không qua Kong.

Để thêm một service, thêm một mục vào `services` trong `kong/kong.yml` rồi chạy:

```powershell
docker compose restart kong
```

## Cây thư mục

```text
collection-service/
  src/main/java/vn/bsclab/collection/
    controller/              nhận yêu cầu HTTP và gọi service
    service/, service/impl/  quy tắc nghiệp vụ
    repository/              truy vấn database
    entity/, enums/          bảng dữ liệu và danh mục
    model/request/           dữ liệu vào của API
    model/response/          dữ liệu ra của API
    model/mapper/            chuyển entity thành dữ liệu ra
    validator/               kiểm tra dữ liệu nhập
    security/, config/       người dùng đọc từ token, quyền gọi API
    exception/, handler/     lỗi và cách trả lỗi
  src/main/resources/db/migration/   script database, chạy bằng Flyway
contracts/openapi/           đặc tả API
kong/                        định tuyến API
keycloak/                    realm, vai trò và tài khoản thử
.kiro/                       hook và skill cho Kiro
```

## Unit test

```powershell
cd collection-service
.\mvnw test
```

## Dùng với Kiro

- **Hook `unit-test`**: mỗi khi Kiro làm xong một lượt có sửa mã Java, unit test tự chạy. Test hỏng thì Kiro nhận phần lỗi và sửa tiếp. Hỏng ba lần liền thì Kiro dừng và báo lại.
- **Skill `bsc-code-review`**: gõ `/bsc-code-review` để review phần vừa sửa theo mẫu chung và checklist bảo mật.
- Khi mở cả hai repo trong một cửa sổ, mở `bsc-lab-be` trước rồi mới thêm `bsc-lab-fe`, vì hook tìm script từ thư mục được mở đầu tiên.
- Hook chỉ chạy khi workspace đã được đánh dấu tin cậy và Kiro thấy `JAVA_HOME` của JDK 25.
