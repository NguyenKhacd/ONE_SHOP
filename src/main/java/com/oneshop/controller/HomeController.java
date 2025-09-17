package com.oneshop.controller;

import com.oneshop.model.Category;
import com.oneshop.model.Product;
import com.oneshop.service.CategoryService;
import com.oneshop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * Controller cho trang chủ và các trang public
 */
@Controller
@RequestMapping("/")
public class HomeController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private CategoryService categoryService;
    
    /**
     * Trang chủ
     */
    @GetMapping
    public String home(Model model) {
        // Lấy danh sách category active
        List<Category> categories = categoryService.findAllActiveCategoriesSorted();
        model.addAttribute("categories", categories);
        
        // Lấy sản phẩm featured
        List<Product> featuredProducts = productService.findFeaturedProducts();
        model.addAttribute("featuredProducts", featuredProducts);
        
        // Lấy sản phẩm mới nhất
        Pageable pageable = PageRequest.of(0, 8);
        List<Product> latestProducts = productService.findLatestProducts(pageable);
        model.addAttribute("latestProducts", latestProducts);
        
        // Lấy sản phẩm bán chạy nhất
        List<Product> topSellingProducts = productService.findTopSellingProducts(pageable);
        model.addAttribute("topSellingProducts", topSellingProducts);
        
        return "home";
    }
    
    /**
     * Trang giới thiệu
     */
    @GetMapping("/about")
    public String about() {
        return "about";
    }
    
    /**
     * Trang liên hệ
     */
    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }
    
    /**
     * Trang chính sách
     */
    @GetMapping("/policy")
    public String policy() {
        return "policy";
    }
    
    /**
     * Trang điều khoản
     */
    @GetMapping("/terms")
    public String terms() {
        return "terms";
    }
}

