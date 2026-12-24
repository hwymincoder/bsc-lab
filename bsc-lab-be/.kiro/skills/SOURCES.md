# Nguồn các skill Spring Tools

- **Repo:** https://github.com/spring-projects/spring-tools, thư mục `agent-plugins/spring-tools`
- **Tag:** `v2.5.0`
- **Commit:** `227fa53c508549e19a2f3a27b5241f5195fd8af9`
- **Ngày cài:** 2026-12-24
- **Giấy phép:** EPL-1.0
- **Skill:** `architecture`, `beans`, `create-spring-boot-project`, `endpoints`, `project-info`, `quickfix`, `refresh`, `spring-review`, `spring-versions`, `validate`

Khác bản gốc duy nhất một chỗ: đã xóa dòng `allowed-tools:` trong mỗi `SKILL.md`, theo hướng dẫn cho OpenCode trong README của plugin.

`bsc-code-review` là skill riêng của dự án, không thuộc nguồn này.

## Cách cập nhật

1. Clone tag mới ra ngoài repo: `git clone --depth 1 --branch <tag> https://github.com/spring-projects/spring-tools.git`
2. Thay `tools/spring-tools/` bằng `agent-plugins/spring-tools/` của bản clone.
3. Chép lại từng thư mục trong `tools/spring-tools/skills/` vào `.kiro/skills/`, rồi xóa dòng `allowed-tools:` trong mỗi `SKILL.md`.
4. Chạy `node tools/spring-tools/install.js --dest tools/spring-tools-data/language-server/<phiên bản>` để tải JAR mới. Không chạy thì server tự tải ở lần khởi động đầu.
5. Sửa tag, commit và ngày trong file này, rồi kết nối lại `spring-tools` trong Kiro.
