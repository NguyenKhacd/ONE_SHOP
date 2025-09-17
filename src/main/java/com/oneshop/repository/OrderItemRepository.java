package com.oneshop.repository;

import com.oneshop.model.OrderItem;
import com.oneshop.model.Order;
import com.oneshop.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository cho OrderItem entity
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    /**
     * Tìm order items theo order
     */
    List<OrderItem> findByOrderOrderByIdAsc(Order order);
    
    /**
     * Tìm order items theo product
     */
    List<OrderItem> findByProductOrderByCreatedAtDesc(Product product);
    
    /**
     * Đếm số lượng đã bán của product
     */
    @Query("SELECT SUM(oi.quantity) FROM OrderItem oi WHERE oi.product = :product")
    Integer getTotalSoldQuantity(@Param("product") Product product);
    
    /**
     * Tìm sản phẩm bán chạy nhất
     */
    @Query("SELECT oi.product, SUM(oi.quantity) as totalSold FROM OrderItem oi GROUP BY oi.product ORDER BY totalSold DESC")
    List<Object[]> findTopSellingProducts();
    
    /**
     * Tính tổng doanh thu theo product
     */
    @Query("SELECT SUM(oi.totalPrice) FROM OrderItem oi WHERE oi.product = :product")
    Double getTotalRevenueByProduct(@Param("product") Product product);
    
    /**
     * Tìm order items theo khoảng giá
     */
    @Query("SELECT oi FROM OrderItem oi WHERE oi.unitPrice BETWEEN :minPrice AND :maxPrice")
    List<OrderItem> findByPriceRange(@Param("minPrice") Double minPrice, @Param("maxPrice") Double maxPrice);
    
    /**
     * Đếm số order items theo order
     */
    long countByOrder(Order order);
    
    /**
     * Đếm số order items theo product
     */
    long countByProduct(Product product);
    
    /**
     * Tìm order items có số lượng lớn nhất
     */
    @Query("SELECT oi FROM OrderItem oi ORDER BY oi.quantity DESC")
    List<OrderItem> findTopQuantityItems();
    
    /**
     * Tìm order items có giá trị cao nhất
     */
    @Query("SELECT oi FROM OrderItem oi ORDER BY oi.totalPrice DESC")
    List<OrderItem> findTopValueItems();
}

