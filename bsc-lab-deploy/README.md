# bsc-lab-deploy

Hạ tầng, cấu hình và CI/CD.

## Thành phần

- Cấu hình từng môi trường, pipeline, manifest
- Checklist bàn giao, HDCD
- Không lưu mật khẩu, khóa hay token trong repo

## Vai trò sử dụng

QC, TTCNTT, Dev Lead

## Trạng thái

Mới có khung thư mục, chưa có cấu hình nào.

## Kiến trúc

```text
bsc-lab-deploy/
  base/                   cấu hình chung cho mọi môi trường
    shell/
    collection-mfe/
    collection-service/
    kong/
  overlays/               phần khác nhau của từng môi trường
    dev/
    sit/
  ci/                     mẫu pipeline GitLab dùng chung cho be và fe
  handover/               checklist bàn giao, HDCD, nhật ký version
```

`overlays/<môi trường>` lấy cấu hình từ `base/` rồi chỉ ghi phần khác: phiên bản image, số bản chạy, địa chỉ, tài nguyên.

## Môi trường

| Môi trường | Cách deploy (SDLC tr.4-5) | Thư mục |
|---|---|---|
| DEV | Merge vào `develop` thì pipeline tự deploy | `overlays/dev` |
| SIT | Gắn tag trên `develop` rồi bấm deploy | `overlays/sit` |
| UAT, ANBM, Tải | Như SIT | Thêm khi cần: `uat`, `anbm`, `load` |
| PreProd | Cài rồi test hồi quy trước khi trình phê duyệt | Thêm khi cần: `preprod` |
| PROD | Pipeline chỉ build image, TTCNTT cài đặt | Thêm khi cần: `prod` |

## Quy tắc

- Mỗi ứng dụng có một thư mục trong `base/`, cùng tên với ứng dụng.
- Không sửa `base/` để phục vụ riêng một môi trường.
- Không có bước tự deploy lên PROD.
- Không lưu mật khẩu, khóa hay token. Cấu hình chỉ ghi tên của secret.
- Mỗi lần cài ghi lại phiên bản, người duyệt và cách quay lui trong `handover/` (Thông tư 09/2020/TT-NHNN, Điều 41.1).
- Checklist bàn giao đủ 6 nhóm: DB, Config, SOA-ESB, DATA, IDM, Source (SDLC tr.4).
- Script database nằm trong `bsc-lab-be`. Chạy trên máy cá nhân cũng dùng `docker-compose.yml` của repo đó.

## Chưa chốt

- Công cụ cài lên OpenShift. Khung `base/` và `overlays/` giả định dùng Kustomize.
- TTCNTT cài PROD từ repo này hay từ bộ cài bàn giao riêng.

## Tham khảo

Đây là khung đề xuất, không phải chuẩn chính thức của ngành ngân hàng.

- [Argo CD](https://argo-cd.readthedocs.io/en/stable/user-guide/best_practices/): khuyên tách repo cấu hình khỏi repo mã nguồn.
- [Bank of Anthos](https://github.com/GoogleCloudPlatform/bank-of-anthos/tree/main/src/accounts/userservice/k8s), ngân hàng mẫu của Google: chia `base` và `overlays` theo môi trường.
- [Mẫu GitOps cho OpenShift](https://github.com/redhat-cop/gitops-standards-repo-template) của cộng đồng Red Hat: tách cấu hình chung và cấu hình từng cụm.
