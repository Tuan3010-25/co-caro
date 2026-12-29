# Cờ Caro AI

Ứng dụng Android chơi cờ caro với máy, chạy hoàn toàn offline.
Bài tập số 2, học phần Phát triển ứng dụng trên thiết bị di động (Android), mã TEE0419.

## 1. Tác giả

| Mục | Thông tin |
|---|---|
| Họ tên | Nghiêm Văn Tuấn |
| Mã sinh viên | K235480106076 |
| Lớp | K59KTP.K01 |

## 2. Ý tưởng

Cờ caro là trò chơi quen thuộc với học sinh, sinh viên nhưng cần hai người. Ứng dụng cho phép chơi một mình với máy, luyện từ mức dễ đến mức khó, không cần mạng hay tài khoản.

## 3. Luật chơi

- Bàn cờ 15x15, người chơi và máy đánh luân phiên X và O.
- Thắng khi có 5 quân liên tiếp trở lên theo hàng ngang, dọc hoặc chéo.
- Đúng 5 quân nhưng bị đối phương chặn cả hai đầu thì không tính thắng.
- Hết ô mà không ai thắng thì hòa.

## 4. Chức năng chính

- Chọn độ khó, chọn đi trước hoặc đi sau
- Phóng to, thu nhỏ, kéo bàn cờ
- Đánh dấu nước vừa đi, tô sáng đường thắng
- Hoàn tác, gợi ý nước đi, ván mới
- Thống kê thắng, thua, hòa theo độ khó
- Giữ nguyên ván cờ khi xoay màn hình

## 5. Cách máy chơi

| Mức | Cách chọn nước đi |
|---|---|
| Dễ | Chặn nước thắng ngay, còn lại đánh ngẫu nhiên gần các quân đã có |
| Vừa | Chấm điểm từng ô theo mẫu hai, ba, bốn (bị chặn hay còn mở) |
| Khó | Minimax với cắt tỉa alpha-beta, độ sâu 3-4, tối đa 2 giây mỗi nước |

Ở mọi mức, nếu có nước thắng thì máy đánh ngay.

## 6. Công nghệ

- Ngôn ngữ: Kotlin
- Giao diện: Jetpack Compose
- Công cụ: Google AI Studio, Android Studio, GitHub
- Mã nguồn tách thành: logic bàn cờ, AI, ViewModel, giao diện

## 7. Các bước thực hiện

### Bước 1. Xây dựng prompt

1. Đưa ý tưởng và yêu cầu vào công cụ AI.
2. Trao đổi, chỉnh sửa đến khi có prompt hoàn chỉnh.

![Trao đổi và prompt](images/1.png)

### Bước 2. Sinh mã nguồn bằng Google AI Studio

1. Vào aistudio.google.com, chọn **New app**, rồi **Build an Android app**.
2. Dán prompt vào ô nhập.

![Prompt trong AI Studio](images/1.png)

3. Bấm nút mũi tên, chờ sinh code xong.
4. Chơi thử trong khung xem trước.

![Kết quả sinh code](images/3.png)

### Bước 3. Đẩy mã nguồn lên GitHub

1. Trong AI Studio, bấm biểu tượng GitHub và đăng nhập.
2. Tạo repo mới, chọn **Public**, rồi push.

![Đẩy mã nguồn lên GitHub](images/2.png)

### Bước 4. Clone về Android Studio

1. Trên GitHub, bấm **Code** và copy link repo.
2. Trong Android Studio, chọn **Clone Repository**, dán link.
3. Chờ Gradle đồng bộ xong.

![Clone về Android Studio](images/4.png)

![Đồng bộ dự án](images/5.png)

### Bước 5. Build APK

1. Mở menu **Build**, chọn mục tạo APK.
2. Chờ build xong. File thường nằm ở `app/build/outputs/apk/debug/`.

![build](images/6.png)

![Kết quả build](images/62.png)

### Bước 6. Chạy ứng dụng trên điện thoại và máy ảo
1. trên máy ảo 

![Chạy ứng dụng 1](images/7.png) 

![Chạy ứng dụng 1](images/8.png)

2. **Điện thoại thật:** bật USB debugging trong Tùy chọn nhà phát triển, cắm cáp. **Máy ảo:** tạo thiết bị trong Device Manager.
3. Chọn thiết bị và bấm **Run**.

<p>
  <img src="images/10.png" width="250">
  <img src="images/11.png" width="250">
  <img src="images/12.png" width="250">
</p>

