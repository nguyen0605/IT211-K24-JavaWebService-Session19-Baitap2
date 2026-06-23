# BT2 - Access Token bị lộ: Hậu quả và cách phòng tránh

## 1. Phân tích hai lỗ hổng chính

### Hardcode secret key

Đoạn mã cũ lưu secret key ngay trong source code:

```java
private static final String HARDCODED_SECRET_KEY = "...";
```

Rủi ro:

- Lộ qua kho mã nguồn, log, reverse engineering hoặc dump bộ nhớ.
- Khi biết đúng secret key, kẻ tấn công có thể tự ký token giả mạo.
- Hệ thống sẽ không phân biệt được token thật và token giả nếu chữ ký hợp lệ.

### Access Token sống quá lâu

Đoạn mã cũ đặt:

```java
private static final long ACCESS_TOKEN_EXPIRATION_DAYS = 30;
```

Rủi ro:

- Token bị đánh cắp có thể bị lạm dụng trong 30 ngày.
- Tăng mạnh thời gian khai thác trái phép.
- Khó khoanh vùng và giảm thiểu thiệt hại nếu người dùng không phát hiện sớm.

## 2. Hậu quả khi bị khai thác

- Mạo danh người dùng thường hoặc quản trị viên.
- Tạo lệnh giao dịch trái phép.
- Đọc dữ liệu nhạy cảm của khách hàng.
- Duy trì truy cập trái phép trong thời gian dài nếu token sống 30 ngày.

## 3. Cách khắc phục đã triển khai

### Secret key

- Không còn hardcode trong luồng production.
- `SecureTokenService()` đọc secret từ biến môi trường `JWT_SECRET_KEY`.
- Có kiểm tra độ dài tối thiểu 32 byte để phù hợp HS256.

### Thời gian sống token

- Đổi từ `30 ngày` sang `15 phút`.
- Dùng `TimeUnit.MINUTES.toMillis(15)` thông qua `Duration`.

## 4. Mô phỏng trong project

Project có:

- `SecureTokenService`: service đã sửa an toàn hơn.
- `AttackSimulationRunner`: mô phỏng token hợp lệ và token giả mạo.
- `SecureTokenServiceTest`: chứng minh bằng test.

Test xác nhận:

- Token hợp lệ hết hạn đúng sau 15 phút.
- Token giả mạo ký bằng secret key khác bị từ chối.
- Secret key quá ngắn bị chặn ngay từ đầu.

## 5. Cách cấu hình biến môi trường

PowerShell:

```powershell
$env:JWT_SECRET_KEY="mot_secret_key_dai_hon_32_byte_de_dung_cho_hs256"
```

Sau đó chạy:

```bash
gradlew test
gradlew bootRun
```

## 6. Kết luận

Hai lỗi nghiêm trọng của bản cũ là:

- hardcode secret key
- để Access Token sống quá lâu

Bản đã sửa giảm đáng kể rủi ro bằng cách đưa secret ra biến môi trường, kiểm tra độ mạnh của key, rút ngắn TTL xuống 15 phút, và có mô phỏng token giả mạo bị từ chối.
