package com.ss14_01.service;

public class PaymentService {
//    public class FlashSaleService {
//
//        public void buyNow(Long customerId,
//                           Long productId,
//                           Integer quantity) {
//
//            Session session = HibernateUtil
//                    .getSessionFactory()
//                    .openSession();
//
//            Transaction tx = null;
//
//            try {
//
//                tx = session.beginTransaction();
//
//                // Khóa dòng dữ liệu sản phẩm
//                Product product = session.find(
//                        Product.class,
//                        productId,
//                        LockModeType.PESSIMISTIC_WRITE
//                );
//
//                // Kiểm tra tồn tại
//                if (product == null) {
//                    throw new RuntimeException(
//                            "Sản phẩm không tồn tại"
//                    );
//                }
//
//                // Kiểm tra tồn kho
//                if (product.getStock() < quantity) {
//
//                    throw new RuntimeException(
//                            "Sản phẩm đã hết hàng"
//                    );
//                }
//
//                // Trừ kho
//                product.setStock(
//                        product.getStock() - quantity
//                );
//
//                session.update(product);
//
//                // Tạo đơn hàng
//                Order order = new Order(
//                        customerId,
//                        productId,
//                        quantity
//                );
//
//                session.persist(order);
//
//                // Commit
//                tx.commit();
//
//                System.out.println(
//                        "Đặt hàng thành công!"
//                );
//
//            } catch (OptimisticLockException e) {
//
//                if (tx != null) {
//                    tx.rollback();
//                }
//
//                System.out.println(
//                        "Hệ thống đang bận, vui lòng thử lại sau"
//                );
//
//            } catch (Exception e) {
//
//                if (tx != null) {
//                    tx.rollback();
//                }
//
//                System.out.println(
//                        "Lỗi: " + e.getMessage()
//                );
//
//            } finally {
//
//                session.close();
//            }
//        }
//    }
}
//Phần 1 - Phân tích bài toán
//1. Input / Output
//        Input
//
//Khi khách hàng nhấn:
//
//Mua ngay
//
//Hệ thống nhận:
//
//productId
//        customerId
//quantity
//
//Ví dụ:
//
//productId = 1
//quantity = 1
//Output
//Nếu còn hàng
//Đặt hàng thành công
//Tạo Order
//Giảm stock
//Nếu hết hàng
//Sản phẩm đã hết hàng
//Nếu nhiều người mua cùng lúc gây tranh chấp
//Hệ thống đang bận, vui lòng thử lại sau
//2. Vấn đề Concurrency (Bán lố)
//
//Giả sử kho còn:
//
//stock = 1
//
//Có 2 thread cùng chạy:
//
//Thread A	Thread B
//Đọc stock = 1	Đọc stock = 1
//Trừ còn 0	Trừ còn 0
//Commit	Commit
//
//Kết quả:
//
//Có 2 đơn hàng thành công
//Trong khi chỉ còn 1 sản phẩm
//
//=> Over-selling (Bán lố)
//
//3. Giải pháp đề xuất
//
//Có 2 cách phổ biến:
//
//Giải pháp	Ý tưởng
//Optimistic Lock	Dùng @Version để phát hiện xung đột
//Pessimistic Lock	Khóa dòng dữ liệu ngay khi đọc
//Chọn giải pháp
//
//Trong Flash Sale:
//
//Concurrency rất cao
//
//=> Dùng:
//
//Pessimistic Write Lock
//
//Vì:
//
//Chặn thread khác sửa cùng lúc
//An toàn hơn cho nghiệp vụ kho
//Tránh bán lố tuyệt đối
//4. Luồng xử lý Transaction
//Bắt đầu Transaction
//        ↓
//Khóa sản phẩm (PESSIMISTIC_WRITE)
//        ↓
//Kiểm tra stock
//        ↓
//Nếu stock <= 0
//        ↓
//Rollback + báo hết hàng
//        ↓
//Nếu còn hàng
//        ↓
//Tạo Order
//        ↓
//Trừ stock
//        ↓
//Commit
//        ↓
//Kết thúc
