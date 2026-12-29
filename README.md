# Cờ Caro AI

Ứng dụng Android native **Cờ Caro AI** được xây dựng hoàn toàn bằng **Kotlin** và **Jetpack Compose**, hoạt động **100% offline**, không cần API key, không yêu cầu đăng nhập và không xin bất kỳ quyền truy cập nào trên thiết bị.

## Ý tưởng

Cờ Caro là trò chơi chiến thuật dân gian quen thuộc trên bàn cờ 15×15. Mục tiêu của ứng dụng là mang đến trải nghiệm đánh cờ mượt mà, trực quan với phong cách bàn cờ giấy ấm kết hợp quân cờ X đỏ son và O chàm truyền thống, cùng 3 cấp độ máy (AI) từ cơ bản đến nâng cao để người chơi luyện tập mọi lúc mọi nơi mà không cần Internet.

## Luật chơi

- Bàn cờ tiêu chuẩn **15×15** ô (225 ô), có đánh tọa độ `A–O` và `1–15`.
- Người chơi và máy thay phiên nhau đánh quân **X** (đi trước) và **O** (đi sau).
- Thắng khi có **5 quân liên tiếp trở lên** theo hàng ngang, cột dọc hoặc đường chéo.
- **Ngoại lệ luật chặn hai đầu**: Trường hợp có **đúng 5 quân liên tiếp** nhưng bị quân đối phương chặn cả hai đầu thì **chưa tính thắng**. Nếu từ 6 quân trở lên thì vẫn thắng.
- Khi bàn cờ đầy 225 ô mà không ai thắng thì kết quả là **Hòa**.

## Chức năng chính

1. **Trang chủ**:
   - Chọn độ khó AI (**Dễ**, **Vừa**, **Khó**).
   - Chọn lượt đi (**Đi trước — quân X** hoặc **Đi sau — quân O**).
   - Tiếp tục ván đang chơi nếu quay lại trang chủ giữa chừng.
   - Xem **Thống kê** thắng/thua/hòa và tỉ lệ thắng theo từng độ khó (có thể xóa thống kê).
   - Xem **Luật chơi** kèm sơ đồ minh họa trực quan luật chặn hai đầu.
2. **Màn hình ván đấu**:
   - Bàn cờ 15×15 **phóng to, thu nhỏ (chụm 2 ngón / chạm đúp / nút + −)** và **kéo di chuyển** mượt mà.
   - Đánh dấu rõ **nước vừa đi**, tô sáng và kẻ **đường thắng** khi kết thúc ván.
   - Hiển thị trạng thái **"Máy đang nghĩ..."** và **khóa thao tác đánh** khi AI đang tính toán.
   - Các nút **Hoàn tác**, **Gợi ý**, **Ván mới**.
   - **Xoay màn hình không mất ván** (quản lý trạng thái bằng `ViewModel` + `StateFlow`), tự động chuyển bố cục ngang/dọc hợp lý.
3. **Kết thúc ván**:
   - Hộp thoại thông báo **Bạn thắng! / Bạn thua! / Hòa cờ!** kèm thống kê cập nhật.
   - Các nút **Chơi lại**, **Về trang chủ** và **Xem bàn cờ**.
4. **Trí tuệ nhân tạo (chạy trên coroutine nền `Dispatchers.Default`)**:
   - **Mọi mức độ**: ưu tiên đánh thắng ngay nếu có nước thắng trong 1 lượt.
   - **Dễ**: chặn nước thắng ngay của đối thủ, còn lại đánh ngẫu nhiên gần các quân đã có.
   - **Vừa**: chấm điểm từng ô ứng viên theo các mẫu 2, 3, 4 (mở/bị chặn, cả mẫu cách 1 ô), cân bằng giữa tấn công và phòng thủ.
   - **Khó**: thuật toán **Minimax kết hợp cắt tỉa Alpha-Beta** và lặp sâu dần độ sâu **3–4**, chỉ xét ô gần quân đã đánh, sắp xếp nước đi trước khi duyệt, giới hạn tối đa **2 giây mỗi nước**.

## Cấu trúc mã nguồn

```text
app/src/main/java/com/example/
├── model/          # Mô hình dữ liệu: CellState, Difficulty, Position, Move, GameResult, GameStats
├── game/           # Luật chơi 15x15 (chặn hai đầu) và mô hình bàn cờ: CaroRules, CaroBoard
├── ai/             # Chấm điểm mẫu và AI 3 cấp độ: PatternEvaluator, CaroAi
├── data/           # Lưu trữ thống kê offline bằng SharedPreferences: StatsRepository
├── viewmodel/      # Quản lý trạng thái ván đấu, coroutine nền: CaroUiState, CaroViewModel
├── ui/
│   ├── theme/      # Bảng màu, font Be Vietnam Pro & JetBrains Mono, Material 3 Theme
│   ├── components/ # Bàn cờ tương tác Canvas, hộp thoại Thống kê / Luật chơi / Kết thúc
│   └── screens/    # HomeScreen, GameScreen (hỗ trợ cả dọc và ngang)
└── MainActivity.kt # Khởi tạo edge-to-edge và điều hướng màn hình
```

## Cách chạy

1. Mở thư mục dự án bằng **Android Studio** (bản mới hỗ trợ Kotlin & AGP 9.x).
2. Chờ Gradle đồng bộ phụ thuộc (không cần cấu hình API key hay file `.env`).
3. Chọn máy ảo hoặc thiết bị Android (Android 7.0 / API 24 trở lên) và nhấn **Run**.
4. Chạy bộ kiểm thử đơn vị (unit test cho luật thắng/thua và AI chặn nước bốn):

```bash
./gradlew :app:testDebugUnitTest
```

## Tác giả

- **Họ và tên**: Nghiêm Văn Tuấn
- **Mã sinh viên**: K235480106076
- **Lớp**: K59KTP.K01
