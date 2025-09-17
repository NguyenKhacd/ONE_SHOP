package com.oneshop.service;

import com.oneshop.model.Category;
import com.oneshop.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service cho Category management
 */
@Service
@Transactional
public class CategoryService {
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    /**
     * Tạo category mới
     */
    public Category createCategory(Category category) {
        return categoryRepository.save(category);
    }
    
    /**
     * Cập nhật category
     */
    public Category updateCategory(Category category) {
        return categoryRepository.save(category);
    }
    
    /**
     * Tìm category theo ID
     */
    @Transactional(readOnly = true)
    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }
    
    /**
     * Tìm category theo tên
     */
    @Transactional(readOnly = true)
    public Optional<Category> findByName(String name) {
        return categoryRepository.findByName(name);
    }
    
    /**
     * Lấy tất cả category active
     */
    @Transactional(readOnly = true)
    public List<Category> findAllActiveCategories() {
        return categoryRepository.findByIsActiveTrue();
    }
    
    /**
     * Lấy tất cả category active và sắp xếp theo sortOrder
     */
    @Transactional(readOnly = true)
    public List<Category> findAllActiveCategoriesSorted() {
        return categoryRepository.findByIsActiveTrueOrderBySortOrderAsc();
    }
    
    /**
     * Tìm kiếm category theo tên
     */
    @Transactional(readOnly = true)
    public List<Category> searchCategoriesByName(String name) {
        return categoryRepository.findByNameContaining(name);
    }
    
    /**
     * Lấy category có nhiều sản phẩm nhất
     */
    @Transactional(readOnly = true)
    public List<Category> findTopCategoriesByProductCount() {
        return categoryRepository.findTopCategoriesByProductCount();
    }
    
    /**
     * Kiểm tra tên category đã tồn tại
     */
    @Transactional(readOnly = true)
    public boolean isNameExists(String name) {
        return categoryRepository.existsByName(name);
    }
    
    /**
     * Xóa category (soft delete)
     */
    public void deleteCategory(Long id) {
        Optional<Category> categoryOpt = categoryRepository.findById(id);
        if (categoryOpt.isPresent()) {
            Category category = categoryOpt.get();
            category.setIsActive(false);
            categoryRepository.save(category);
        }
    }
    
    /**
     * Kích hoạt/tắt category
     */
    public void toggleCategoryStatus(Long id) {
        Optional<Category> categoryOpt = categoryRepository.findById(id);
        if (categoryOpt.isPresent()) {
            Category category = categoryOpt.get();
            category.setIsActive(!category.getIsActive());
            categoryRepository.save(category);
        }
    }
    
    /**
     * Đếm số sản phẩm trong category
     */
    @Transactional(readOnly = true)
    public long countActiveProductsByCategory(Long categoryId) {
        return categoryRepository.countActiveProductsByCategory(categoryId);
    }
    
    /**
     * Cập nhật thứ tự sắp xếp
     */
    public void updateSortOrder(Long id, Integer sortOrder) {
        Optional<Category> categoryOpt = categoryRepository.findById(id);
        if (categoryOpt.isPresent()) {
            Category category = categoryOpt.get();
            category.setSortOrder(sortOrder);
            categoryRepository.save(category);
        }
    }
}

