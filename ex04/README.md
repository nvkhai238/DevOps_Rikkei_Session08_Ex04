# Bài 4: Tích hợp CI/CD tự động Pull Image từ GHCR

## Kết quả

- Workflow: [.github/workflows/ci.yml](../.github/workflows/ci.yml).
- Run thành công: https://github.com/nvkhai238/DevOps_Rikkei_Session08_Ex04/actions/runs/49360351020 (job `pull-verify` chạy khoảng 10 giây).
- Image được pull: `ghcr.io/nvkhai238/devops_rikkei_session08_ex04:1.0.0` (service [payment-service](payment-service)).

## ci.yml làm gì

1. `permissions`: chỉ cấp cho `GITHUB_TOKEN` quyền `contents: read` và `packages: read` (đọc package, không ghi).
2. Đổi tên repo sang chữ thường: `${GITHUB_REPOSITORY,,}` (cú pháp bash) rồi ghi vào `GITHUB_ENV` để các step sau dùng `$IMAGE`.
3. `docker login ghcr.io -u ${{ github.actor }}` với mật khẩu là `secrets.GITHUB_TOKEN`, truyền qua `--password-stdin` để token không nằm trong dòng lệnh. Không cần PAT cá nhân.
4. `docker pull`, rồi `docker run -d` (chế độ nền), chờ endpoint `/api/payment/ping` trả về `UP`, in `docker ps`.

Job chỉ tải image đã build sẵn nên rất nhanh (khoảng 10 giây), so với vài phút nếu phải checkout, cài JDK và biên dịch lại bằng Gradle.

## Image ở đâu ra

Package phải tồn tại trước khi pull. Workflow phụ [publish.yml](../.github/workflows/publish.yml) (chạy tay một lần, `permissions: packages: write`) build Dockerfile multi-stage của payment-service và push tag `1.0.0`. Vì push bằng `GITHUB_TOKEN` của chính repo này, GHCR tự liên kết package với repo.

## Các lỗi đã thử thật (lịch sử Actions)

| Run | Thay đổi | Kết quả |
|---|---|---|
| #1 ci.yml | `docker pull ghcr.io/${{ github.repository }}:1.0.0` | Failure: `invalid reference format: repository name (nvkhai238/DevOps_Rikkei_Session08_Ex04) must be lowercase` |
| #2 ci.yml | đổi sang chữ thường, `permissions` chỉ có `contents: read` | Success |
| #3, #4 ci.yml | thêm `packages: read`, chạy container verify, sửa cảnh báo shellcheck | Success |

Nhận xét về run #2: thiếu `packages: read` mà vẫn pull được. Lý do: package này do workflow của chính repo push lên, nên được liên kết với repo và kế thừa quyền truy cập của repo. Với package của repo khác hoặc package tạo bằng PAT (chưa cấp quyền cho repo này trong Package settings > Manage Actions access), pull sẽ bị từ chối (`denied`). Vẫn khai báo `packages: read` để workflow ghi rõ nó cần gì và không phụ thuộc cấu hình mặc định.

## Kiểm tra cú pháp

Trong lab Ubuntu 24.04, chạy `rhysd/actionlint` trên cả hai workflow: 0 lỗi (ảnh `lab_actionlint.png`).

## Bằng chứng

- `actions_run_success.png`: trang run thành công.
- `actions_history.png`: lịch sử các lần chạy (1 lần đỏ do chữ hoa, các lần sau xanh).
- `actions_logs.png`: log (`gh run view --log`): publish, lỗi chữ hoa, đăng nhập thành công, pull, container verify Up.
- `lab_actionlint.png`, `run-output.txt`: log thật.
