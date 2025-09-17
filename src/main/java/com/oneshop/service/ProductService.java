package com.oneshop.service;

import com.oneshop.model.Product;
import com.oneshop.model.Category;
import com.oneshop.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service cho Product management
 */
@Service
@Transactional
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    /**
     * Tạo sản phẩm mới
     */
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }
    
    /**
     * Cập nhật sản phẩm
     */
    public Product updateProduct(Product product) {
        return productRepository.save(product);
    }
    
    /**
     * Tìm sản phẩm theo ID
     */
    @Transactional(readOnly = true)
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }
    
    /**
     * Tìm sản phẩm theo SKU
     */
    @Transactional(readOnly = true)
    public Optional<Product> findBySku(String sku) {
        return productRepository.findBySku(sku);
    }
    
    /**
     * Lấy tất cả sản phẩm active
     */
    @Transactional(readOnly = true)
    public List<Product> findAllActiveProducts() {
        return productRepository.findByIsActiveTrue();
    }
    
    /**
     * Lấy sản phẩm theo category
     */
    @Transactional(readOnly = true)
    public List<Product> findProductsByCategory(Category category) {
        return productRepository.findByCategoryAndIsActiveTrue(category);
    }
    
    /**
     * Lấy sản phẩm theo category với phân trang
     */
    @Transactional(readOnly = true)
    public Page<Product> findProductsByCategory(Category category, Pageable pageable) {
        return productRepository.findByCategoryAndIsActiveTrue(category, pageable);
    }
    
    /**
     * Lấy sản phẩm featured
     */
    @Transactional(readOnly = true)
    public List<Product> findFeaturedProducts() {
        return productRepository.findByIsFeaturedTrueAndIsActiveTrue();
    }
    
    /**
     * Lấy sản phẩm theo khoảng giá
     */
    @Transactional(readOnly = true)
    public List<Product> findProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return productRepository.findByPriceBetweenAndIsActiveTrue(minPrice, maxPrice);
    }
    
    /**
     * Lấy sản phẩm theo khoảng giá với phân trang
     */
    @Transactional(readOnly = true)
    public Page<Product> findProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return productRepository.findByPriceBetweenAndIsActiveTrue(minPrice, maxPrice, pageable);
    }
    
    /**
     * Lấy sản phẩm còn hàng
     */
    @Transactional(readOnly = true)
    public List<Product> findInStockProducts() {
        return productRepository.findByStockQuantityGreaterThanAndIsActiveTrue(0);
    }
    
    /**
     * Tìm kiếm sản phẩm theo keyword
     */
    @Transactional(readOnly = true)
    public List<Product> searchProducts(String keyword) {
        return productRepository.findByNameContaining(keyword);
    }
    
    /**
     * Tìm kiếm sản phẩm theo keyword với phân trang
     */
    @Transactional(readOnly = true)
    public Page<Product> searchProducts(String keyword, Pageable pageable) {
        return productRepository.findByNameContaining(keyword, pageable);
    }
    
    /**
     * Lấy sản phẩm bán chạy nhất
     */
    @Transactional(readOnly = true)
    public List<Product> findTopSellingProducts(Pageable pageable) {
        return productRepository.findTopSellingProducts(pageable);
    }
    
    /**
     * Lấy sản phẩm mới nhất
     */
    @Transactional(readOnly = true)
    public List<Product> findLatestProducts(Pageable pageable) {
        return productRepository.findByIsActiveTrueOrderByCreatedAtDesc(pageable);
    }
    
    /**
     * Lấy sản phẩm theo thương hiệu
     */
    @Transactional(readOnly = true)
    public List<Product> findProductsByBrand(String brand) {
        return productRepository.findByBrandAndIsActiveTrue(brand);
    }
    
    /**
     * Lấy sản phẩm có giá thấp nhất
     */
    @Transactional(readOnly = true)
    public List<Product> findCheapestProducts(Pageable pageable) {
        return productRepository.findCheapestProducts(pageable);
    }
    
    /**
     * Lấy sản phẩm có giá cao nhất
     */
    @Transactional(readOnly = true)
    public List<Product> findMostExpensiveProducts(Pageable pageable) {
        return productRepository.findMostExpensiveProducts(pageable);
    }
    
    /**
     * Kiểm tra SKU đã tồn tại
     */
    @Transactional(readOnly = true)
    public boolean isSkuExists(String sku) {
        return productRepository.existsBySku(sku);
    }
    
    /**
     * Xóa sản phẩm (soft delete)
     */
    public void deleteProduct(Long id) {
        Optional<Product> productOpt = productRepository.findById(id);
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            product.setIsActive(false);
            productRepository.save(product);
        }
    }
    
    /**
     * Cập nhật số lượng tồn kho
     */
    public void updateStockQuantity(Long productId, Integer quantity) {
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            product.setStockQuantity(quantity);
            productRepository.save(product);
        }
    }
    
    /**
     * Giảm số lượng tồn kho
     */
    public boolean reduceStock(Long productId, Integer quantity) {
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            if (product.getStockQuantity() >= quantity) {
                product.setStockQuantity(product.getStockQuantity() - quantity);
                productRepository.save(product);
                return true;
            }
        }
        return false;
    }
    
    /**
     * Tăng số lượng tồn kho
     */
    public void increaseStock(Long productId, Integer quantity) {
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            product.setStockQuantity(product.getStockQuantity() + quantity);
            productRepository.save(product);
        }
    }
    
    /**
     * Đếm số sản phẩm theo category
     */
    @Transactional(readOnly = true)
    public long countProductsByCategory(Category category) {
        return productRepository.countByCategoryAndIsActiveTrue(category);
    }
    
    /**
     * Đếm số sản phẩm theo thương hiệu
     */
    @Transactional(readOnly = true)
    public long countProductsByBrand(String brand) {
        return productRepository.countByBrandAndIsActiveTrue(brand);
    }
    
    /**
     * Toggle featured status
     */
    public void toggleFeaturedStatus(Long id) {
        Optional<Product> productOpt = productRepository.findById(id);
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            product.setIsFeatured(!product.getIsFeatured());
            productRepository.save(product);
        }
    }
}

