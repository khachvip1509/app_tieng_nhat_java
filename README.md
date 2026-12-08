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
- Lộ trình tiếng Nhật theo thứ tự: học bảng và luyện viết Hiragana, âm ghép, học bảng và luyện viết Katakana, âm ghép, từ ghép, từ vựng, chủ đề, ôn tập trắc nghiệm và bài kiểm tra.
- Bảng Hiragana/Katakana có cách đọc romaji, cùng thẻ ôn tập; tiến độ mở khóa bài tiếp theo được lưu trên thiết bị.
- Mỗi phase kana có bài kiểm tra 10 câu, luân phiên chọn romaji theo kana và chọn kana theo romaji; cần đúng ít nhất 8 câu để mở phase kế tiếp.
- Chạm vào kana trong bảng hoặc thẻ ôn để nghe phát âm tiếng Nhật bằng TextToSpeech của thiết bị.
- Phần tiếng Anh có bốn hội thoại giao tiếp, mỗi bài 12 lượt với TTS tiếng Anh (en-US), phụ đề tiếng Anh và nút hiện/ẩn bản dịch theo từng câu.
- Video giao tiếp mở kết quả tìm kiếm YouTube theo chủ đề; ứng dụng không tải hoặc sao chép video/phụ đề từ bên ngoài.
- Bài hát tiếng Anh có lời và bản dịch theo từng câu; nội dung mẫu dùng các bài hát truyền thống thuộc phạm vi công cộng.
- Bài luyện viết kana có hoạt ảnh thứ tự nét và ước lượng độ chính xác dựa trên số lượng, hình dạng, hướng và thứ tự nét.
- Bottom navigation, menu nhanh, cài đặt và animation chuyển màn hình.

## Dữ liệu thứ tự nét kana

`app/src/main/assets/kana_strokes.json` chứa đường nét của 46 Hiragana và 46 Katakana cơ bản, được chuyển đổi từ [KanjiVG](https://github.com/KanjiVG/kanjivg). Dữ liệu của Ulrich Apel được phân phối theo [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/); các đường dẫn đã chuyển đổi trong ứng dụng cũng tuân theo giấy phép này. Điểm luyện viết là ước lượng cục bộ từ đường vẽ, không phải đánh giá chữ viết tay bằng mô hình nhận dạng.

## Cấu trúc

- `data/model`, `data/repository`: mô hình ngôn ngữ, nội dung và hợp đồng repository.
- `domain/usecase`: các use case truy xuất nội dung và ghi nhận hoàn thành.
- `ui`: Activity, ViewModel, ViewModel factory và màn hình luyện viết.

Thêm ngôn ngữ mới bằng cách đăng ký `LanguageOption` cùng bộ từ vựng và mẫu luyện viết trong repository; giao diện quiz và các luồng học dùng chung dữ liệu này.

Nội dung hội thoại tiếng Anh mẫu do ứng dụng biên soạn. Video được tìm kiếm trực tiếp trên YouTube; lời bài hát mẫu được giới hạn ở các bài truyền thống thuộc phạm vi công cộng.
