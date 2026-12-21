# Quản lý schema bằng Flyway

Flyway tạo và thay đổi bảng. Entity chỉ ánh xạ tới bảng có sẵn; Hibernate chạy với `ddl-auto: validate` và từ chối khởi động nếu entity lệch với database.

| Thư mục (`backend/src/main/resources`) | Nội dung | Môi trường |
|---|---|---|
| `db/migration` | `V1`–`V9`: sequence, bảng, khóa ngoại, index | Mọi môi trường |
| `db/seed` | `R__seed_dev_data.sql`: dữ liệu mẫu, chỉ nạp khi bảng `users` trống | Chỉ dev |

## Khi cần đổi schema

1. Tạo file mới, ví dụ `V10__add_note_to_trips.sql`.
2. Sửa entity cho khớp.
3. Khởi động lại backend: Flyway chạy file mới, sau đó Hibernate kiểm tra.

Không sửa file `V` đã chạy: Flyway so checksum và sẽ báo lỗi. Muốn sửa thì viết file `V` tiếp theo.
Thêm giá trị vào enum lưu trong database thì phải có migration cập nhật ràng buộc `CHECK` tương ứng (tên dạng `ck_<bảng>_<cột>`).

Quy ước tên: `pk_<bảng>`, `uk_<bảng>_<cột>`, `fk_<bảng>_<cột>`, `ck_<bảng>_<cột>`, `idx_<bảng>_<cột>`.

## Tạo lại database local từ đầu

Lệnh này xóa toàn bộ dữ liệu local:

```bash
dropdb vexeviet_local && createdb vexeviet_local
```

Sau đó khởi động backend, bảng và dữ liệu mẫu sẽ được tạo lại.

## Chuyển production sang Flyway (chưa thực hiện)

Production đang có bảng do Hibernate tạo, và Flyway đang tắt trong `application-prod.yaml`. Làm thử trên một bản sao (Neon branch) trước.

1. Sao lưu: `pg_dump "$PROD_URL" > prod-backup.sql`.
2. So schema: `pg_dump --schema-only` của production với một database mới tạo từ `V1`–`V9`. Cột, kiểu dữ liệu và sequence phải khớp; nếu lệch thì sửa trước khi đi tiếp. Khác biệt đã biết:
   - Tên ràng buộc do Hibernate sinh (`uk_...`, `fk...`) khác quy ước mới.
   - Khóa chính `user_roles` cũ gồm 3 cột, bản mới chỉ có `user_roles_id`.
   - Production chưa có các index `idx_...`.
3. Kiểm tra bảng `flyway_schema_history`. Nếu đã có (lịch sử `V1.1`–`V71` cũ) thì đổi tên để giữ lại:
   `ALTER TABLE flyway_schema_history RENAME TO flyway_schema_history_old;`
4. Sửa `application-prod.yaml`:

   ```yaml
   spring:
     jpa:
       hibernate:
         ddl-auto: validate
     flyway:
       enabled: true
       locations: classpath:db/migration
       baseline-on-migrate: true
       baseline-version: 9
   ```

   Flyway sẽ đánh dấu `V1`–`V9` là đã có và chỉ chạy từ `V10`.
5. Viết `V10` để đồng bộ các khác biệt ở bước 2, chạy thử trên bản sao rồi mới deploy.
6. Sau lần deploy đầu thành công, bỏ `baseline-on-migrate`.

Không thêm `db/seed` vào `locations` của production.
