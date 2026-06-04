

#  Phân tích bài toán: Token hết hạn sớm (Access Token)

## 1. Bối cảnh hệ thống

Hệ thống sử dụng **JSON Web Token (JWT)** để xác thực người dùng trong các API thương mại điện tử. Khi người dùng đăng nhập thành công, hệ thống sẽ cấp một Access Token để truy cập tài nguyên như giỏ hàng, thông tin cá nhân và đơn hàng.

Access Token có thời gian sống ngắn nhằm tăng tính bảo mật.

---

## 2. Vấn đề phát sinh

Sau khi triển khai, người dùng gặp lỗi:

* Bị đăng xuất liên tục chỉ sau vài phút hoặc thậm chí vài chục giây
* Phải đăng nhập lại nhiều lần gây gián đoạn trải nghiệm

---

## 3. Phân tích nguyên nhân trong code

Trong lớp `TokenService`, thời gian hết hạn được khai báo:

```java
private final long ACCESS_TOKEN_EXPIRATION_MS = TimeUnit.SECONDS.toMillis(30);
```

###  Ý nghĩa thực tế:

* Token chỉ có hiệu lực **30 giây**
* Sau 30 giây, token hết hạn và bị từ chối khi validate

Trong khi đó, yêu cầu nghiệp vụ quy định:

* Access Token phải có thời gian sống **15 phút**

---

## 4. Nguyên nhân gốc rễ

Lỗi nằm ở việc cấu hình sai đơn vị thời gian:

* Code hiện tại: `TimeUnit.SECONDS.toMillis(30)` → 30 giây
* Nghiệp vụ yêu cầu: 15 phút

 Đây là sự sai lệch giữa:

* **Implementation (code)**
* **Business requirement (nghiệp vụ)**

---

## 5. Hậu quả

* User bị logout liên tục
* Trải nghiệm người dùng bị gián đoạn
* Hệ thống mất tính “liền mạch” khi sử dụng

---

## 6. Kết luận

Vấn đề không nằm ở JWT hay logic validate, mà nằm ở **cấu hình thời gian hết hạn Access Token bị đặt sai (30 giây thay vì 15 phút)**. Cần điều chỉnh lại để phù hợp với yêu cầu nghiệp vụ, đảm bảo trải nghiệm người dùng ổn định hơn.

