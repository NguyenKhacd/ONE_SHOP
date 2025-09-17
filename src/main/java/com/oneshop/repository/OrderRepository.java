package com.oneshop.repository;

import com.oneshop.model.Order;
import com.oneshop.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository cho Order entity
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    /**
     * Tìm order theo order number
     */
    Optional<Order> findByOrderNumber(String orderNumber);
    
    /**
     * Tìm orders của user
     */
    List<Order> findByUserOrderByCreatedAtDesc(User user);
    
    /**
     * Tìm orders của user với phân trang
     */
    Page<Order> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    /**
     * Tìm orders theo status
     */
    List<Order> findByStatusOrderByCreatedAtDesc(Order.OrderStatus status);
    
    /**
     * Tìm orders theo status với phân trang
     */
    Page<Order> findByStatusOrderByCreatedAtDesc(Order.OrderStatus status, Pageable pageable);
    
    /**
     * Tìm orders trong khoảng thời gian
     */
    List<Order> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Tìm orders của user theo status
     */
    List<Order> findByUserAndStatusOrderByCreatedAtDesc(User user, Order.OrderStatus status);
    
    /**
     * Đếm orders theo status
     */
    long countByStatus(Order.OrderStatus status);
    
    /**
     * Đếm orders của user
     */
    long countByUser(User user);
    
    /**
     * Tìm orders chưa được xử lý
     */
    @Query("SELECT o FROM Order o WHERE o.status IN ('PENDING', 'CONFIRMED') ORDER BY o.createdAt ASC")
    List<Order> findPendingOrders();
    
    /**
     * Tìm orders cần giao hàng
     */
    @Query("SELECT o FROM Order o WHERE o.status = 'PROCESSING' ORDER BY o.createdAt ASC")
    List<Order> findOrdersToShip();
    
    /**
     * Tìm orders đã giao hàng
     */
    @Query("SELECT o FROM Order o WHERE o.status = 'SHIPPED' ORDER BY o.shippedAt ASC")
    List<Order> findShippedOrders();
    
    /**
     * Tìm orders đã hoàn thành
     */
    @Query("SELECT o FROM Order o WHERE o.status = 'DELIVERED' ORDER BY o.deliveredAt DESC")
    List<Order> findDeliveredOrders();
    
    /**
     * Tìm orders bị hủy
     */
    @Query("SELECT o FROM Order o WHERE o.status = 'CANCELLED' ORDER BY o.updatedAt DESC")
    List<Order> findCancelledOrders();
    
    /**
     * Tìm orders theo tên người nhận
     */
    @Query("SELECT o FROM Order o WHERE o.recipientName LIKE %:name% ORDER BY o.createdAt DESC")
    List<Order> findByRecipientNameContaining(@Param("name") String name);
    
    /**
     * Tìm orders theo số điện thoại
     */
    @Query("SELECT o FROM Order o WHERE o.recipientPhone LIKE %:phone% ORDER BY o.createdAt DESC")
    List<Order> findByRecipientPhoneContaining(@Param("phone") String phone);
    
    /**
     * Tìm orders theo phương thức thanh toán
     */
    List<Order> findByPaymentMethodOrderByCreatedAtDesc(String paymentMethod);
    
    /**
     * Tìm orders theo trạng thái thanh toán
     */
    List<Order> findByPaymentStatusOrderByCreatedAtDesc(String paymentStatus);
    
    /**
     * Tính tổng doanh thu theo khoảng thời gian
     */
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = 'DELIVERED' AND o.createdAt BETWEEN :startDate AND :endDate")
    Double calculateRevenueByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    /**
     * Đếm số orders theo khoảng thời gian
     */
    @Query("SELECT COUNT(o) FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate")
    long countOrdersByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}

