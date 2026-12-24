# Nguồn của các skill

Hai skill dưới đây do đội Angular viết, chép nguyên văn, không sửa.

| | |
|---|---|
| Skill | `angular-developer`, `angular-new-app` |
| Giới thiệu | https://angular.dev/ai/agent-skills |
| Repo nguồn | https://github.com/angular/skills |
| Nhánh | `22.3.x`, cùng phiên bản với Angular 22.3.4 của dự án |
| Commit | `eb322750e9e49b657a3e8d9cf820fed3e416d3ec` |
| Commit tương ứng ở angular/angular | `96264137a11a25571408162a6a44d367d6da122e` |
| Giấy phép | MIT, ghi trong phần đầu của mỗi `SKILL.md` |
| Ngày cài | 24/12/2026 |

## Cập nhật

Làm khi dự án lên phiên bản Angular mới, hoặc khi cần bản sửa mới nhất của cùng nhánh.

1. Tải nhánh cùng phiên bản Angular của dự án vào một thư mục mới nằm ngoài repo. Không lấy `main`, vì `main` đi theo bản Angular kế tiếp.

   ```powershell
   git clone -c core.autocrlf=false --depth 1 --branch 22.3.x https://github.com/angular/skills <thư mục tạm>
   ```

2. Đọc phần thay đổi. Có script hoặc lệnh lạ thì dừng lại.
3. Xóa hai thư mục skill cũ ở đây rồi chép bản mới vào, để không sót file đã bị bỏ.
4. Ghi lại nhánh, commit và ngày vào bảng trên. Lấy commit bằng `git rev-parse HEAD`.

Quy ước riêng của dự án ghi ở `.kiro/steering/angular.md`, không ghi vào skill, vì lần cập nhật sau sẽ mất.
