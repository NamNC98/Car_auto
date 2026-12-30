# DriveNova Auto — Android Car Dashboard & Android Auto Companion

Ứng dụng bảng điều khiển ô tô viết mới hoàn toàn bằng **Kotlin + Jetpack Compose** (Android 11+ / API 30+, không cần root), thiết kế giao diện kính mờ hiện đại cho màn hình xe.

## Tính năng chính
1. **Chia đa màn hình 1–4 ô linh hoạt**: Kéo thanh chia để đổi kích thước, hoán đổi vị trí ô, đổi mô-đun (NovaMap, NovaTube, Trình duyệt, Tin nhắn & Cuộc gọi) không tắt ứng dụng đang chạy.
2. **Trợ lý giọng nói tiếng Việt (`vi-VN`)**: Hỗ trợ bấm trên thanh Dock hoặc bấm đúp phím vô lăng (`KEYCODE_MEDIA_NEXT` / `KEYCODE_HEADSETHOOK`) để mở app vào đúng ô, đổi bố cục, tăng/giảm âm lượng, chuyển giao diện sáng/tối.
3. **Bong bóng tốc độ GPS & Cảnh báo giới hạn**: Kéo thả tự do, 3 kiểu giao diện (Tròn cổ điển, Thể thao, Tối giản), tự đổi màu cảnh báo khi vượt ngưỡng.
4. **Thanh Dock thông minh + Lịch âm Việt Nam**: Tùy chỉnh 4 cạnh (Trái/Phải/Trên/Dưới), 3 kiểu nền (Đặc/Kính mờ/Trong suốt), tự ẩn thành nút nổi, tích hợp đồng hồ & lịch tháng có ngày âm tính toán chính xác theo múi giờ UTC+7.
5. **Tùy biến giao diện & Cử chỉ đa điểm**: 6 màu nhấn, 9 nền màu, tự chuyển Sáng/Tối theo khung giờ; vuốt 2 ngón dọc để chỉnh âm lượng, chạm 3 ngón mở danh sách ứng dụng.
6. **Âm thanh EQ & Tự động hóa kết nối**: 4 cấu hình Equalizer, tự động hạ nhỏ nhạc khi đọc chỉ đường (`AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`), tự dừng nhạc khi ngắt kết nối xe, chế độ tiết kiệm pin màn hình (OLED Dim).
7. **Hai chế độ Lite & Pro + Android Auto Service**: Hỗ trợ `androidx.car.app.CarAppService` chuẩn Android Auto và lối tắt mở nhanh Tùy chọn nhà phát triển.

## Cách mở & biên dịch
1. Giải nén `DriveNovaAuto.zip`.
2. Mở thư mục `DriveNovaAuto` bằng **Android Studio Ladybug (2024.2+)** trở lên.
3. Chờ Gradle đồng bộ (JDK 17, Compile SDK 35, Min SDK 30).
4. Nhấn **Run** để cài đặt lên thiết bị Android 11+ hoặc máy ảo Android Auto (DHU).

## Tự động build file APK bằng GitHub Actions (Không cần cài Android Studio)
1. Giải nén `DriveNovaAuto.zip` và tải toàn bộ các tệp bên trong thư mục `DriveNovaAuto` (bao gồm cả thư mục ẩn `.github/workflows/build-apk.yml`) lên một repository GitHub mới (nhánh `main`).
2. Vào tab **Actions** trên GitHub → chọn workflow **Build DriveNova Auto APK** (tự động chạy khi push, hoặc bấm **Run workflow**).
3. Sau khoảng 3–5 phút khi chạy xong (dấu tích xanh), mở lần chạy đó và tải tệp **`DriveNovaAuto-debug-apk`** ở mục **Artifacts**, giải nén để lấy `app-debug.apk` cài lên điện thoại Android 11+.
