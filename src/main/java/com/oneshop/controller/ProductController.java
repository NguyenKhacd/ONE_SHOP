package com.oneshop.controller;

import com.oneshop.model.Category;
import com.oneshop.model.Product;
import com.oneshop.service.CategoryService;
import com.oneshop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Controller cho quản lý sản phẩm
 */
@Controller
@RequestMapping("/products")
public class ProductController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private CategoryService categoryService;
    
    /**
     * Danh sách sản phẩm
     */
    @GetMapping
    public String listProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String brand,
            Model model) {
        
        // Tạo Pageable
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Product> products;
        
        // Lọc theo category
        if (categoryId != null) {
            Optional<Category> categoryOpt = categoryService.findById(categoryId);
            if (categoryOpt.isPresent()) {
                products = productService.findProductsByCategory(categoryOpt.get(), pageable);
                model.addAttribute("selectedCategory", categoryOpt.get());
            } else {
                products = productService.searchProducts(keyword != null ? keyword : "", pageable);
            }
        }
        // Lọc theo khoảng giá
        else if (minPrice != null && maxPrice != null) {
            products = productService.findProductsByPriceRange(minPrice, maxPrice, pageable);
        }
        // Tìm kiếm theo keyword
        else if (keyword != null && !keyword.trim().isEmpty()) {
            products = productService.searchProducts(keyword, pageable);
        }
        // Mặc định
        else {
            products = productService.searchProducts("", pageable);
        }
        
        // Lấy danh sách category cho filter
        List<Category> categories = categoryService.findAllActiveCategoriesSorted();
        
        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", products.getTotalPages());
        model.addAttribute("totalElements", products.getTotalElements());
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("keyword", keyword);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("brand", brand);
        
        return "products/list";
    }
    
    /**
     * Chi tiết sản phẩm
     */
    @GetMapping("/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        Optional<Product> productOpt = productService.findById(id);
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            model.addAttribute("product", product);
            
            // Lấy sản phẩm liên quan (cùng category)
            List<Product> relatedProducts = productService.findProductsByCategory(product.getCategory());
            relatedProducts.remove(product); // Loại bỏ sản phẩm hiện tại
            if (relatedProducts.size() > 4) {
                relatedProducts = relatedProducts.subList(0, 4);
            }
            model.addAttribute("relatedProducts", relatedProducts);
            
            return "products/detail";
        } else {
            return "redirect:/products";
        }
    }
    
    /**
     * Sản phẩm theo category
     */
    @GetMapping("/category/{categoryId}")
    public String productsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model) {
        
        Optional<Category> categoryOpt = categoryService.findById(categoryId);
        if (categoryOpt.isPresent()) {
            Category category = categoryOpt.get();
            Pageable pageable = PageRequest.of(page, size);
            Page<Product> products = productService.findProductsByCategory(category, pageable);
            
            model.addAttribute("products", products);
            model.addAttribute("category", category);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", products.getTotalPages());
            model.addAttribute("totalElements", products.getTotalElements());
            
            return "products/category";
        } else {
            return "redirect:/products";
        }
    }
    
    /**
     * Sản phẩm featured
     */
    @GetMapping("/featured")
    public String featuredProducts(Model model) {
        List<Product> featuredProducts = productService.findFeaturedProducts();
        model.addAttribute("featuredProducts", featuredProducts);
        model.addAttribute("title", "Sản phẩm nổi bật");
        
        return "products/featured";
    }
    
    /**
     * Sản phẩm mới nhất
     */
    @GetMapping("/latest")
    public String latestProducts(Model model) {
        Pageable pageable = PageRequest.of(0, 20);
        List<Product> latestProducts = productService.findLatestProducts(pageable);
        model.addAttribute("latestProducts", latestProducts);
        model.addAttribute("title", "Sản phẩm mới nhất");
        
        return "products/latest";
    }
    
    /**
     * Sản phẩm bán chạy
     */
    @GetMapping("/bestsellers")
    public String bestsellerProducts(Model model) {
        Pageable pageable = PageRequest.of(0, 20);
        List<Product> bestsellerProducts = productService.findTopSellingProducts(pageable);
        model.addAttribute("bestsellerProducts", bestsellerProducts);
        model.addAttribute("title", "Sản phẩm bán chạy");
        
        return "products/bestsellers";
    }
    
    /**
     * Tìm kiếm sản phẩm
     */
    @GetMapping("/search")
    public String searchProducts(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productService.searchProducts(q, pageable);
        
        model.addAttribute("products", products);
        model.addAttribute("keyword", q);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", products.getTotalPages());
        model.addAttribute("totalElements", products.getTotalElements());
        
        return "products/search";
    }
}

