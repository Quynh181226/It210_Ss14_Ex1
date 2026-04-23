package com.ss14;

//Create by Quynh at 7:19 CH on 23/04/2026
public class PhanTichEx1 {
//    Phần 1: Phân tích Logic "Hiện trường giả"
//    1. Tại sao Đơn hàng bị cập nhật sai trạng thái?
//    Khi bạn thực hiện trace code, bạn sẽ thấy một sự thật phũ phàng:
//
//    Mặc định của Hibernate: Khi bạn gọi session.update(order), và sau đó session.close() ở khối finally, Hibernate có thể thực hiện cơ chế Auto-commit hoặc tự động đẩy dữ liệu xuống DB (Flush) trước khi đóng session tùy thuộc vào cấu hình.
//
//    Thiếu rào chắn Giao dịch: Trong code hiện tại, bạn không hề mở một Transaction nào. Các câu lệnh session.update() chạy một cách rời rạc.
//
//    Lỗi Nuốt Exception: Ở khối catch, bạn chỉ in ra dòng chữ "Lỗi hệ thống" mà không có bất kỳ hành động Rollback nào. Khi RuntimeException xảy ra giữa chừng, luồng code nhảy thẳng xuống finally để đóng session, nhưng lệnh update(order) có thể đã được thực thi trước đó và lưu vĩnh viễn vào DB.
//
//    2. Vòng đời Transaction đang thiếu những lệnh quan trọng nào?
//    Code của bạn đang bỏ qua 3 bước "sinh tử" của một Transaction trong Hibernate thuần (Native Hibernate):
//
//    session.beginTransaction(): Lệnh này để đánh dấu điểm bắt đầu của một khối công việc nguyên tử. Nó báo với DB: "Từ giờ đến khi tôi ra lệnh dừng, hãy gom tất cả các lệnh SQL lại thành một nhóm".
//
//    transaction.commit(): Sau khi tất cả các bước (Update Order và Update Wallet) thành công, bạn phải gọi lệnh này để xác nhận lưu dữ liệu vĩnh viễn.
//
//    transaction.rollback(): Đây là bước cực kỳ quan trọng nằm trong khối catch. Nếu có bất kỳ lỗi nào xảy ra ở giữa, lệnh này sẽ hủy bỏ toàn bộ những gì đã làm từ lúc beginTransaction, đưa dữ liệu về trạng thái sạch ban đầu.
}
