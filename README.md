# Ứng Dụng Chat Hỗ Trợ Khách Hàng với Spring Boot & WebSocket

Dự án xây dựng chức năng **Chat hỗ trợ khách hàng thời gian thực** sử dụng **Spring Boot 3**, **WebSocket**, giao thức **STOMP** và **SockJS**.

---

## 1. Tìm hiểu cơ chế hoạt động của WebSocket

### 1.1. WebSocket là gì?
**WebSocket** (RFC 6455) là giao thức truyền thông hai chiều đồng thời (**Full-Duplex**) hoạt động trên một kết nối TCP duy nhất giữa Client (trình duyệt) và Server.

Khác với mô hình HTTP truyền thống (Request–Response một chiều, nơi client luôn phải chủ động gửi request), WebSocket cho phép **Server chủ động đẩy dữ liệu (push)** xuống Client ngay khi có sự kiện mới với độ trễ rất thấp.

### 1.2. Quá trình thiết lập kết nối (Opening Handshake)
1. Client gửi một HTTP `GET` request thông thường kèm các header nâng cấp giao thức:
   ```http
   GET /ws HTTP/1.1
   Host: localhost:8080
   Upgrade: websocket
   Connection: Upgrade
   Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==
   Sec-WebSocket-Version: 13
   ```
2. Nếu Server hỗ trợ WebSocket, Server phản hồi mã **`101 Switching Protocols`**:
   ```http
   HTTP/1.1 101 Switching Protocols
   Upgrade: websocket
   Connection: Upgrade
   Sec-WebSocket-Accept: s3pPLMBiTxaQ9kYGzzhZRbK+xOo=
   ```
3. Sau bước bắt tay này, kết nối HTTP được nâng cấp thành kết nối WebSocket TCP bền vững. Hai bên trao đổi dữ liệu dưới dạng các **frame** siêu nhẹ cho đến khi một trong hai bên gửi Close Frame.

### 1.3. So sánh WebSocket với HTTP Polling
| Tiêu chí | HTTP Polling | WebSocket |
| :--- | :--- | :--- |
| **Hướng giao tiếp** | Một chiều (Client hỏi -> Server trả lời) | Hai chiều song công (Full-Duplex) |
| **Kết nối** | Tạo mới / lặp lại liên tục | Giữ nguyên 1 kết nối TCP duy nhất |
| **Header overhead** | Lớn (mỗi request đều gửi lại HTTP headers) | Rất nhỏ (chỉ vài byte frame header) |
| **Độ trễ** | Phụ thuộc chu kỳ polling | Thời gian thực (Real-time) |

### 1.4. Vai trò của STOMP và SockJS trong Spring Boot
- **STOMP (Simple Text Oriented Messaging Protocol)**: Là giao thức con (sub-protocol) chạy trên WebSocket, định nghĩa sẵn các khái niệm `CONNECT`, `SUBSCRIBE`, `SEND`, `MESSAGE` theo mô hình **Publish–Subscribe** (giúp dễ dàng tách phòng chat theo topic như `/topic/room.SUP-1001`).
- **SockJS**: Thư viện fallback tự động chuyển sang HTTP Long Polling nếu trình duyệt hoặc mạng/proxy không hỗ trợ WebSocket thuần.

---

## 2. Kiến trúc hệ thống

```mermaid
sequenceDiagram
    participant C as Khách hàng (/customer.html)
    participant S as Spring Boot Server (STOMP Broker)
    participant A as Nhân viên (/agent.html)

    C->>S: POST /api/rooms (Tạo phòng hỗ trợ SUP-1001)
    S-->>A: Broadcast /topic/support.rooms (Cập nhật danh sách phòng)
    C->>S: SUBSCRIBE /topic/room.SUP-1001
    A->>S: SUBSCRIBE /topic/room.SUP-1001 & SEND /app/chat.agentJoin/SUP-1001
    S-->>C: Broadcast thông báo nhân viên đã tham gia
    C->>S: SEND /app/chat.sendMessage/SUP-1001
    S-->>A: Broadcast tin nhắn tới /topic/room.SUP-1001
    A->>S: SEND /app/chat.sendMessage/SUP-1001
    S-->>C: Broadcast phản hồi tới /topic/room.SUP-1001
```

---

## 3. Tính năng chính
- **Phía Khách hàng (`/customer.html`)**:
  - Tạo phiên hỗ trợ theo chủ đề (Tư vấn sản phẩm, Hỗ trợ kỹ thuật, Thanh toán & Đơn hàng, Khiếu nại).
  - Nhận mã phòng tự động (`SUP-1001`, `SUP-1002`, ...).
  - Gửi/nhận tin nhắn thời gian thực, hiển thị trạng thái **đang nhập... (typing indicator)**, kết thúc phiên chat.
- **Phía Nhân viên hỗ trợ (`/agent.html`)**:
  - Xem danh sách phiên hỗ trợ cập nhật tự động theo thời gian thực cùng số tin nhắn chưa đọc và trạng thái (`Chờ hỗ trợ`, `Đang hỗ trợ`, `Đã đóng`).
  - Tiếp nhận phòng, xem lịch sử hội thoại, phản hồi nhanh bằng mẫu câu (Quick Replies), đóng phiên khi hoàn tất.
- **Chế độ Demo song song (`/demo.html`)**:
  - Hiển thị cả Khách hàng và Nhân viên trên cùng một màn hình để kiểm thử trực quan.

---

## 4. Hướng dẫn chạy dự án

### Yêu cầu môi trường
- Java 17 trở lên
- Apache Maven 3.8+

### Chạy ứng dụng
```bash
mvn spring-boot:run
```
Sau khi khởi động thành công, truy cập trình duyệt tại:
- Trang chủ: `http://localhost:8080`
- Khách hàng: `http://localhost:8080/customer.html`
- Nhân viên hỗ trợ: `http://localhost:8080/agent.html`
- Demo song song: `http://localhost:8080/demo.html`

---

## 5. Hướng dẫn đưa dự án lên GitHub để nộp bài
```bash
git init
git add .
git commit -m "Build Spring Boot WebSocket customer support chat"
git branch -M main
git remote add origin https://github.com/<username>/<repo-name>.git
git push -u origin main
```
