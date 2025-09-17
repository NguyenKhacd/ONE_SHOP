package com.oneshop.service;

import com.oneshop.model.Order;
import com.oneshop.model.User;
import com.oneshop.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service cho Order management
 */
@Service
@Transactional
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    /**
     * Tạo order mới
     */
    public Order createOrder(Order order) {
        return orderRepository.save(order);
    }
    
    /**
     * Cập nhật order
     */
    public Order updateOrder(Order order) {
        return orderRepository.save(order);
    }
    
    /**
     * Tìm order theo ID
     */
    @Transactional(readOnly = true)
    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }
    
    /**
     * Tìm order theo order number
     */
    @Transactional(readOnly = true)
    public Optional<Order> findByOrderNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber);
    }
    
    /**
     * Lấy orders của user
     */
    @Transactional(readOnly = true)
    public List<Order> findOrdersByUser(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    /**
     * Lấy orders của user với phân trang
     */
    @Transactional(readOnly = true)
    public Page<Order> findOrdersByUser(User user, Pageable pageable) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user, pageable);
    }
    
    /**
     * Lấy orders theo status
     */
    @Transactional(readOnly = true)
    public List<Order> findOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.findByStatusOrderByCreatedAtDesc(status);
    }
    
    /**
     * Lấy orders theo status với phân trang
     */
    @Transactional(readOnly = true)
    public Page<Order> findOrdersByStatus(Order.OrderStatus status, Pageable pageable) {
        return orderRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
    }
    
    /**
     * Lấy orders trong khoảng thời gian
     */
    @Transactional(readOnly = true)
    public List<Order> findOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(startDate, endDate);
    }
    
    /**
     * Lấy orders của user theo status
     */
    @Transactional(readOnly = true)
    public List<Order> findOrdersByUserAndStatus(User user, Order.OrderStatus status) {
        return orderRepository.findByUserAndStatusOrderByCreatedAtDesc(user, status);
    }
    
    /**
     * Lấy orders chưa được xử lý
     */
    @Transactional(readOnly = true)
    public List<Order> findPendingOrders() {
        return orderRepository.findPendingOrders();
    }
    
    /**
     * Lấy orders cần giao hàng
     */
    @Transactional(readOnly = true)
    public List<Order> findOrdersToShip() {
        return orderRepository.findOrdersToShip();
    }
    
    /**
     * Lấy orders đã giao hàng
     */
    @Transactional(readOnly = true)
    public List<Order> findShippedOrders() {
        return orderRepository.findShippedOrders();
    }
    
    /**
     * Lấy orders đã hoàn thành
     */
    @Transactional(readOnly = true)
    public List<Order> findDeliveredOrders() {
        return orderRepository.findDeliveredOrders();
    }
    
    /**
     * Lấy orders bị hủy
     */
    @Transactional(readOnly = true)
    public List<Order> findCancelledOrders() {
        return orderRepository.findCancelledOrders();
    }
    
    /**
     * Tìm orders theo tên người nhận
     */
    @Transactional(readOnly = true)
    public List<Order> findOrdersByRecipientName(String name) {
        return orderRepository.findByRecipientNameContaining(name);
    }
    
    /**
     * Tìm orders theo số điện thoại
     */
    @Transactional(readOnly = true)
    public List<Order> findOrdersByRecipientPhone(String phone) {
        return orderRepository.findByRecipientPhoneContaining(phone);
    }
    
    /**
     * Lấy orders theo phương thức thanh toán
     */
    @Transactional(readOnly = true)
    public List<Order> findOrdersByPaymentMethod(String paymentMethod) {
        return orderRepository.findByPaymentMethodOrderByCreatedAtDesc(paymentMethod);
    }
    
    /**
     * Lấy orders theo trạng thái thanh toán
     */
    @Transactional(readOnly = true)
    public List<Order> findOrdersByPaymentStatus(String paymentStatus) {
        return orderRepository.findByPaymentStatusOrderByCreatedAtDesc(paymentStatus);
    }
    
    /**
     * Đếm orders theo status
     */
    @Transactional(readOnly = true)
    public long countOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.countByStatus(status);
    }
    
    /**
     * Đếm orders của user
     */
    @Transactional(readOnly = true)
    public long countOrdersByUser(User user) {
        return orderRepository.countByUser(user);
    }
    
    /**
     * Đếm orders theo khoảng thời gian
     */
    @Transactional(readOnly = true)
    public long countOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.countOrdersByDateRange(startDate, endDate);
    }
    
    /**
     * Tính tổng doanh thu theo khoảng thời gian
     */
    @Transactional(readOnly = true)
    public Double calculateRevenueByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        Double revenue = orderRepository.calculateRevenueByDateRange(startDate, endDate);
        return revenue != null ? revenue : 0.0;
    }
    
    /**
     * Cập nhật trạng thái order
     */
    public void updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(status);
            
            // Cập nhật thời gian tương ứng
            if (status == Order.OrderStatus.SHIPPED) {
                order.setShippedAt(LocalDateTime.now());
            } else if (status == Order.OrderStatus.DELIVERED) {
                order.setDeliveredAt(LocalDateTime.now());
            }
            
            orderRepository.save(order);
        }
    }
    
    /**
     * Hủy order
     */
    public void cancelOrder(Long orderId) {
        updateOrderStatus(orderId, Order.OrderStatus.CANCELLED);
    }
    
    /**
     * Xác nhận order
     */
    public void confirmOrder(Long orderId) {
        updateOrderStatus(orderId, Order.OrderStatus.CONFIRMED);
    }
    
    /**
     * Xử lý order
     */
    public void processOrder(Long orderId) {
        updateOrderStatus(orderId, Order.OrderStatus.PROCESSING);
    }
    
    /**
     * Giao hàng
     */
    public void shipOrder(Long orderId) {
        updateOrderStatus(orderId, Order.OrderStatus.SHIPPED);
    }
    
    /**
     * Hoàn thành giao hàng
     */
    public void deliverOrder(Long orderId) {
        updateOrderStatus(orderId, Order.OrderStatus.DELIVERED);
    }
}

