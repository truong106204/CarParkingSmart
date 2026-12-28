# Sửa lỗi bản đồ trong app: ảnh "403 – Access blocked"

## Nguyên nhân
Ảnh bản đồ do máy chủ OpenStreetMap trả về, nó chặn app vì app không tự giới thiệu đúng cách:
1. osmdroid (bản 6.1.18) với nguồn `MAPNIK` luôn gửi `User-Agent = <tên gói>/<versionCode>`
   = `com.example.carparkingsmart/1` — tên mặc định của Android Studio, không cho biết đây là ứng dụng nào.
2. Dòng `userAgentValue = "CarParkingSmart/1.0"` trong `MainActivity.onCreate` **chưa bao giờ được gửi đi**:
   nó bị bỏ qua với nguồn MAPNIK, và còn bị `load()` (gọi ngay sau đó) ghi đè bằng tên gói.

## Đã sửa
- `MapTiles.kt` (file mới): nguồn bản đồ có User-Agent riêng `EVChargingSmart/1.0 (Android; +https://github.com/truong106204/CarParkingSmart)`,
  giới hạn 2 kết nối đồng thời theo đúng chính sách của OSM. Có chỗ dán key MapTiler (miễn phí) để không phụ thuộc OSM.
- `MainActivity.kt`: gọi `load()` trước rồi mới đặt User-Agent; dùng `MapTiles.standard`; xóa một lần
  bộ nhớ đệm cũ chứa ảnh "Access blocked".

## Cách áp dụng
Chép `MainActivity.kt` và `MapTiles.kt` (cùng thư mục `app/src/main/java/com/example/carparkingsmart/`) vào dự án,
Build → cài lại app lên điện thoại. Nếu vẫn thấy ảnh bị chặn: Cài đặt → Ứng dụng → app → Xóa dữ liệu, mở lại.

## Nếu vẫn bị chặn
- Mở trên trình duyệt điện thoại: https://tile.openstreetmap.org/12/3252/1803.png
  - Ra ảnh bản đồ bình thường → OSM chặn riêng app (đã sửa ở trên, cần cài lại bản mới).
  - Ra chữ "Access blocked" → OSM chặn cả địa chỉ IP/mạng bạn đang dùng: đổi mạng (4G/WiFi khác) hoặc dùng MapTiler.
- Dùng MapTiler: đăng ký maptiler.com → lấy key → dán vào `MAPTILER_KEY` trong `MapTiles.kt` → build lại.
