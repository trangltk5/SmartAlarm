# ⏰ SmartAlarm - Ứng Dụng Báo Thức Thông Minh (Android)

> Ứng dụng báo thức trên Android viết bằng **Java**, tích hợp cơ chế chạy nền tin cậy và mini-game thử thách trí tuệ để tắt chuông (Giải toán & Xếp thứ tự số).

## ✨ Tính năng chính

- **Quản lý báo thức đầy đủ:** Thêm, sửa, bật/tắt báo thức kèm nhãn, thời gian (`TimePicker`), tùy chọn lặp lại theo ngày trong tuần và rung.
- **Chọn nhạc chuông hệ thống:** Tích hợp `RingtoneManager` cho phép chọn âm thanh báo thức từ thiết bị.
- **Hoạt động ổn định ở chế độ nền & màn hình khóa:**
  - Lập lịch báo thức chính xác bằng `AlarmManager` (`AlarmScheduler`).
  - Tự động khôi phục lịch báo thức sau khi khởi động lại điện thoại qua `BootReceiver` (`RECEIVE_BOOT_COMPLETED`).
  - Phát âm thanh & rung liên tục bằng Foreground Service (`AlarmService` - `mediaPlayback`).
  - Hiển thị giao diện báo thức đè lên màn hình khóa (`USE_FULL_SCREEN_INTENT`, `showWhenLocked`, `turnScreenOn`).
- **Thử thách tắt báo thức (Wake-up Challenges):**
  - **Giải toán (`MathQuestion`):** Sinh ngẫu nhiên phép tính (`+`, `−`, `×`) với 4 đáp án trắc nghiệm, yêu cầu hoàn thành đủ số lượt để tắt chuông.
  - **Xếp dãy số:** Chế độ chạm các số theo thứ tự tăng dần trên lưới.
- **Lưu trữ cục bộ:** Lưu cấu hình danh sách báo thức bằng `SharedPreferences` kết hợp `JSONArray` / `JSONObject` (`AlarmStorage`).

## 🛠 Công nghệ sử dụng

- **Ngôn ngữ:** Java
- **UI & Components:** AndroidX AppCompat, Material Components, ConstraintLayout, RecyclerView
- **System APIs:** `AlarmManager`, `Foreground Service`, `BroadcastReceiver`, `MediaPlayer`, `Vibrator`, `NotificationChannel`

## 📂 Cấu trúc chính

- `MainActivity.java` & `AlarmAdapter.java`: Hiển thị và quản lý danh sách báo thức.
- `AddEditAlarmActivity.java`: Màn hình tạo/chỉnh sửa báo thức, chọn ngày lặp & nhạc chuông.
- `AlarmScheduler.java`, `AlarmReceiver.java`, `BootReceiver.java`: Lập lịch và khôi phục báo thức.
- `AlarmService.java` & `AlarmRingActivity.java`: Chạy Foreground Service phát chuông và hiển thị màn hình mini-game tắt báo thức.
- `AlarmStorage.java`: Đọc/ghi dữ liệu báo thức dạng JSON.
