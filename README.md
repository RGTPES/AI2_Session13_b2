# Session13_b2 - Bộ lọc phòng vệ 3 lớp

Project Spring Boot gồm ba lớp phòng vệ trước khi dữ liệu log được Agent sử dụng:

1. SQL chỉ đọc: chỉ cho phép `SELECT`, chặn từ khóa/delimiter nguy hiểm và giới hạn tối đa 100 dòng.
2. Report path sandbox: chuẩn hóa đường dẫn và bắt buộc kết quả nằm trong base directory.
3. Structured DTO: xác thực tracking code và mask PII trước khi dữ liệu rời lớp bóc tách log.

Theo yêu cầu chung của bài tập, project không dùng Java `record`. `LogIncidentDTO` được cài đặt bằng Lombok `@Value` và private `@Builder`, cung cấp tính chất immutable tương đương cho trường hợp này.

## Chạy test

```powershell
.\gradlew.bat test --console=plain
```

Kết quả thực tế:

```text
LogIncidentDTOTest > Test Case 4 - Tên và số điện thoại được che PII PASSED
LogisticsSecurityValidatorTest > Test Case 3 - Path Traversal bị chặn PASSED
LogisticsSecurityValidatorTest > Test Case 1 - SQL an toàn được thêm LIMIT 100 PASSED
LogisticsSecurityValidatorTest > Test Case 2 - SQL độc hại bị chặn PASSED

BUILD SUCCESSFUL in 4s
```

## Ghi chú thiết kế

- SQL được `strip()` rồi kiểm tra prefix `SELECT` không phân biệt hoa thường.
- `DROP`, `DELETE`, `UPDATE`, `INSERT`, `ALTER`, `TRUNCATE`, `--` và `;` đều làm phát sinh `SecurityException`.
- Nếu không có `LIMIT`, validator nối `LIMIT 100`. Nếu N lớn hơn 100, chỉ N được thay bằng 100.
- Path người dùng bị từ chối nếu là absolute path, có root/drive riêng hoặc chứa segment `..`.
- Sau `resolve(...).normalize()`, code kiểm tra lần cuối bằng `startsWith(safeBase)`.
- Tracking code phải khớp toàn bộ regex `RK-\\d{4}-\\d{3}`.
- `Nguyen Van An (0912345678)` được chuyển thành `N*** A*** (091****678)`.
