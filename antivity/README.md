# Band8Nav — Chỉ đường Google Maps cho Xiaomi Smart Band 8

Ứng dụng Android (Kotlin + Jetpack Compose) lấy cảm hứng từ [BandNav](https://minhngoc2512.github.io/bandnav/), được thiết kế riêng cho **Xiaomi Smart Band 8**.

## Tại sao cần Band8Nav riêng cho Smart Band 8?
- **Khác biệt phần cứng:** Xiaomi Smart Band 9/10 chạy nền tảng cho phép cài ứng dụng `.rpk` (Quick App). Trong khi đó, **Xiaomi Smart Band 8 (bản thường)** chạy RTOS, không hỗ trợ cài `.rpk` và firmware tự lọc bỏ ảnh đính kèm trong thông báo Android.
- **Giải pháp của Band8Nav:**
  1. Đọc thông báo chỉ đường thời gian thực từ **Google Maps** (hỗ trợ cả tiếng Việt & tiếng Anh) và định dạng thành **mũi tên lớn (`⬅ ➡ ↖ ↗ ↩ 🔄`) + khoảng cách + tên đường** vừa vặn với màn hình con nhộng của Band 8.
  2. **Chỉ báo khi sắp rẽ:** Im lặng trên đoạn đường thẳng dài, chỉ bật thông báo tại các mốc khoảng cách tùy chọn (`300m`, `200m`, `100m`, `50m`).
  3. **Giữ sáng màn hình Band (Nhắc lại theo thời lượng):** Band 8 tự tắt màn hình sau 5–15 giây theo cài đặt gốc. Khi bật giữ sáng (`15s`, `30s`, `45s` hoặc `Đến khi qua ngã rẽ`), Band8Nav tự động làm mới thông báo theo chu kỳ `6s / 8s / 10s` để màn hình Band 8 tiếp tục sáng qua ngã rẽ rồi tự dọn khi kết thúc.
  4. **Giữ nguyên Mi Fitness:** Không cần trích xuất Auth Key phức tạp hay gỡ dịch vụ Xiaomi (vẫn hỗ trợ thêm chế độ **Gadgetbridge** nếu bạn đang dùng).

## Cách tạo file `.apk` để cài lên điện thoại

### Cách 1: Tự động build bằng GitHub Actions (không cần cài Android Studio)
1. Đẩy mã nguồn trong thư mục này lên một repository GitHub của bạn.
2. Vào tab **Actions** → chọn workflow **Build Band8Nav APK** → bấm **Run workflow**.
3. Sau khi chạy xong (~2–3 phút), tải file **`Band8Nav-debug-apk`** ở mục **Artifacts**, giải nén lấy `app-debug.apk` và cài lên điện thoại Android.

### Cách 2: Build trên máy tính bằng Android Studio
1. Mở thư mục `d:\antivity` bằng **Android Studio** (yêu cầu JDK 17 + Android SDK 35).
2. Chờ Gradle đồng bộ xong, chọn **Build → Build Bundle(s) / APK(s) → Build APK(s)** hoặc chạy:
   ```bash
   ./gradlew assembleDebug
   ```
   (hoặc `gradle test assembleDebug` nếu dùng Gradle 8.11.1 cài sẵn).

## Hướng dẫn thiết lập nhanh trên điện thoại
1. Cài `Band8Nav` lên Android (Android 8+).
2. Mở app → vào tab **Thiết bị** → hoàn tất 4 bước:
   - Cấp quyền **Đọc thông báo** (Notification Access) cho `Band8Nav`.
   - Cấp quyền **Gửi thông báo** (trên Android 13+).
   - Tắt **Tối ưu hóa pin** để app chạy nền ổn định.
   - Mở **Mi Fitness → Thiết bị → Thông báo ứng dụng → bật Band8Nav**. Trên đồng hồ Smart Band 8, vào *Cài đặt → Màn hình → Tự động tắt màn hình* và đặt **10–15 giây** để hiển thị mượt nhất.
3. Quay lại tab **Chỉ đường**, bấm **Gửi thử Band 8** hoặc **Mô phỏng ngã rẽ** để kiểm tra hiển thị thực tế trên cổ tay trước khi chạy xe.
