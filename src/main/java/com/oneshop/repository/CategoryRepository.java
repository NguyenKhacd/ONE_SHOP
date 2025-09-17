package com.oneshop.repository;

import com.oneshop.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository cho Category entity
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    /**
     * Tìm category theo tên
     */
    Optional<Category> findByName(String name);
    
    /**
     * Tìm tất cả category active
     */
    List<Category> findByIsActiveTrue();
    
    /**
     * Tìm tất cả category active và sắp xếp theo sortOrder
     */
    List<Category> findByIsActiveTrueOrderBySortOrderAsc();
    
    /**
     * Kiểm tra tên category đã tồn tại chưa
     */
    boolean existsByName(String name);
    
    /**
     * Tìm kiếm category theo tên
     */
    @Query("SELECT c FROM Category c WHERE c.name LIKE %:name%")
    List<Category> findByNameContaining(@Param("name") String name);
    
    /**
     * Đếm số sản phẩm trong category
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.category.id = :categoryId AND p.isActive = true")
    long countActiveProductsByCategory(@Param("categoryId") Long categoryId);
    
    /**
     * Tìm category có nhiều sản phẩm nhất
     */
    @Query("SELECT c FROM Category c WHERE c.isActive = true ORDER BY SIZE(c.products) DESC")
    List<Category> findTopCategoriesByProductCount();
}

