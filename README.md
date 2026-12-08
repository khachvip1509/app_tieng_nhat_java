# Kotoba

Ứng dụng Android học ngoại ngữ bằng Java, Material Design và Gradle Kotlin DSL.

## Yêu cầu

- JDK 17
- Android SDK Platform 35

## Build

Trên Windows, chạy tại thư mục dự án:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
```

APK debug được tạo tại `app/build/outputs/apk/debug/app-debug.apk`.

## Tính năng mẫu

- Chuyển đổi nội dung học tiếng Nhật và tiếng Anh.
- Học từ vựng, luyện viết bằng thao tác vẽ, học theo chủ đề, ôn tập và làm quiz.
- Lộ trình tiếng Nhật theo thứ tự: Hiragana cơ bản và âm ghép, Katakana cơ bản và âm ghép, từ ghép, từ vựng, chủ đề, ôn tập và bài kiểm tra.
- Bảng Hiragana/Katakana có cách đọc romaji, cùng thẻ ôn tập; tiến độ mở khóa bài tiếp theo được lưu trên thiết bị.
- Bottom navigation, menu nhanh, cài đặt và animation chuyển màn hình.

## Cấu trúc

- `data/model`, `data/repository`: mô hình ngôn ngữ, nội dung và hợp đồng repository.
- `domain/usecase`: các use case truy xuất nội dung và ghi nhận hoàn thành.
- `ui`: Activity, ViewModel, ViewModel factory và màn hình luyện viết.

Thêm ngôn ngữ mới bằng cách đăng ký `LanguageOption` cùng bộ từ vựng và mẫu luyện viết trong repository; giao diện quiz và các luồng học dùng chung dữ liệu này.
