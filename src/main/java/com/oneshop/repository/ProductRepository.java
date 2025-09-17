package com.oneshop.repository;

import com.oneshop.model.Product;
import com.oneshop.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repository cho Product entity
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    /**
     * Tìm sản phẩm theo SKU
     */
    Optional<Product> findBySku(String sku);
    
    /**
     * Tìm tất cả sản phẩm active
     */
    List<Product> findByIsActiveTrue();
    
    /**
     * Tìm sản phẩm theo category
     */
    List<Product> findByCategoryAndIsActiveTrue(Category category);
    
    /**
     * Tìm sản phẩm featured
     */
    List<Product> findByIsFeaturedTrueAndIsActiveTrue();
    
    /**
     * Tìm sản phẩm theo khoảng giá
     */
    List<Product> findByPriceBetweenAndIsActiveTrue(BigDecimal minPrice, BigDecimal maxPrice);
    
    /**
     * Tìm sản phẩm còn hàng
     */
    List<Product> findByStockQuantityGreaterThanAndIsActiveTrue(Integer stockQuantity);
    
    /**
     * Kiểm tra SKU đã tồn tại chưa
     */
    boolean existsBySku(String sku);
    
    /**
     * Tìm kiếm sản phẩm theo tên
     */
    @Query("SELECT p FROM Product p WHERE p.name LIKE %:keyword% AND p.isActive = true")
    List<Product> findByNameContaining(@Param("keyword") String keyword);
    
    /**
     * Tìm kiếm sản phẩm theo tên với phân trang
     */
    @Query("SELECT p FROM Product p WHERE p.name LIKE %:keyword% AND p.isActive = true")
    Page<Product> findByNameContaining(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * Tìm sản phẩm theo category với phân trang
     */
    Page<Product> findByCategoryAndIsActiveTrue(Category category, Pageable pageable);
    
    /**
     * Tìm sản phẩm theo khoảng giá với phân trang
     */
    Page<Product> findByPriceBetweenAndIsActiveTrue(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
    
    /**
     * Tìm sản phẩm bán chạy nhất
     */
    @Query("SELECT p FROM Product p WHERE p.isActive = true ORDER BY SIZE(p.orderItems) DESC")
    List<Product> findTopSellingProducts(Pageable pageable);
    
    /**
     * Tìm sản phẩm mới nhất
     */
    List<Product> findByIsActiveTrueOrderByCreatedAtDesc(Pageable pageable);
    
    /**
     * Tìm sản phẩm theo thương hiệu
     */
    List<Product> findByBrandAndIsActiveTrue(String brand);
    
    /**
     * Đếm số sản phẩm theo category
     */
    long countByCategoryAndIsActiveTrue(Category category);
    
    /**
     * Đếm số sản phẩm theo thương hiệu
     */
    long countByBrandAndIsActiveTrue(String brand);
    
    /**
     * Tìm sản phẩm có giá thấp nhất
     */
    @Query("SELECT p FROM Product p WHERE p.isActive = true ORDER BY p.price ASC")
    List<Product> findCheapestProducts(Pageable pageable);
    
    /**
     * Tìm sản phẩm có giá cao nhất
     */
    @Query("SELECT p FROM Product p WHERE p.isActive = true ORDER BY p.price DESC")
    List<Product> findMostExpensiveProducts(Pageable pageable);
}

