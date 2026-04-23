package com.ss14.service;

import com.ss14.model.Order;
import com.ss14.model.Wallet;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    @Autowired
    private SessionFactory sessionFactory;

    public void processPayment(Long orderId, Long walletId, double totalAmount) {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;

        try {
            // 1. Bắt đầu transaction
            transaction = session.beginTransaction();

            // 2. Cập nhật trạng thái đơn hàng
            Order order = session.get(Order.class, orderId);
            if (order == null) {
                throw new RuntimeException("Đơn hàng không tồn tại!");
            }
            order.setStatus("PAID");
            session.update(order);

            // Giả lập lỗi hệ thống bất ngờ (Ví dụ: Mất kết nối đến Service Ví)
            if (true) throw new RuntimeException("Kết nối đến cổng thanh toán thất bại!");

            // 3. Trừ tiền trong ví khách hàng
            Wallet wallet = session.get(Wallet.class, walletId);
            if (wallet == null) {
                throw new RuntimeException("Ví không tồn tại!");
            }
            if (wallet.getBalance() < totalAmount) {
                throw new RuntimeException("Số dư ví không đủ!");
            }
            wallet.setBalance(wallet.getBalance() - totalAmount);
            session.update(wallet);

            // 4. Commit transaction nếu tất cả thành công
            transaction.commit();
            System.out.println("Thanh toán thành công!");
        } catch (Exception e) {
            // 5. Rollback nếu có lỗi xảy ra
            if (transaction != null) {
                try {
                    transaction.rollback();
                    System.out.println("Đã rollback transaction do lỗi: " + e.getMessage());
                } catch (Exception rollbackEx) {
                    System.out.println("Lỗi khi rollback: " + rollbackEx.getMessage());
                }
            }
            System.out.println("Lỗi hệ thống: " + e.getMessage());
            throw e; // Re-throw để caller xử lý
        } finally {
            // 6. Đóng session
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
}