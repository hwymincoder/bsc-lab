---
inclusion: fileMatch
fileMatchPattern: ["{apps,libs}/**/*.{ts,html,css}", "apps/**/*federation*"]
---

# Quy định khi viết code Angular

## Dùng skill

- Tạo hoặc sửa component, service, form, routing, DI, test: kích hoạt skill `angular-developer` trước khi viết mã, rồi đọc file trong `references/` đúng với việc đang làm.
- `angular-new-app` chỉ dùng khi người dùng yêu cầu tạo ứng dụng mới. Không tự chạy trong repo này.
- Skill mâu thuẫn với quy ước của dự án thì theo dự án, và nêu rõ chỗ mâu thuẫn trong câu trả lời.

Ba chỗ skill khác với dự án:

| Việc | Skill hướng dẫn | Dự án này |
|---|---|---|
| Form mới | Signal Forms | Reactive Forms, như `libs/collection/feature-contact-form` |
| Build | `ng build` | `npm run build`. Repo có nhiều ứng dụng, `ng build` không nêu tên thì báo lỗi |
| Tạo file | `ng generate` | Luôn thêm `--project`, `--path` và `--flat`. Thiếu `--path` thì file rơi vào `libs/collection/src/lib/`, sai cấu trúc |

Ví dụ tạo màn hình mới:

```powershell
npx ng generate component case-notes --project=collection --path=libs/collection/feature-case-notes --flat
```

## Quy ước của dự án

- Màn hình mới là một thư mục `libs/<nghiệp vụ>/feature-...`, có `index.ts` và một dòng trong `paths` của `tsconfig.json`.
- Phần gọi API ở `data-access`, phần chỉ hiển thị ở `ui`, kiểu dữ liệu và nhãn tiếng Việt ở `shared-data`. `ui` không gọi API.
- Hai nghiệp vụ không dùng thẳng mã của nhau. Chỉ dùng những gì thư viện khai báo trong `index.ts`.
- Mỗi trường trên form có `label`. Câu lỗi nằm ngay dưới trường và gắn bằng `aria-describedby`.
- Lỗi API đi qua `toApiError`. Lỗi theo trường hiện dưới đúng trường đó.
- Không hiện mã danh mục như `FOLLOW_UP` cho người dùng, dùng nhãn trong `shared-data`.
- Màu, cỡ chữ và khoảng cách lấy từ `libs/shared/ui/theme.css`.
- Không dùng `innerHTML`, `bypassSecurityTrust...`. Không lưu token vào `localStorage`. Không in dữ liệu khách hàng ra console.

## Native Federation

- `apps/shell` là host, `apps/collection-mfe` là remote. Không đổi vai trò này.
- Không sửa `federation.config.mjs`, `federation.manifest.json`, `tsconfig.federation.json` nếu người dùng không yêu cầu.

## Gọi API

- Đường dẫn, tên trường, kiểu và bắt buộc hay không phải theo hợp đồng của `bsc-lab-be`: `../bsc-lab-be/contracts/openapi/collection-api.yaml`.

## Kiểm tra sau khi sửa

Chạy đủ ba lệnh và báo kết quả thật của từng lệnh:

1. `npx prettier --check apps libs`
2. `npm test`
3. `npm run build`

Repo chưa có lint, không tự cài thêm. Skill chỉ là hướng dẫn, không thay cho các lệnh kiểm tra này.
