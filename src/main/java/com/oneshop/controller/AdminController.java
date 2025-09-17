package com.oneshop.controller;

import com.oneshop.model.Category;
import com.oneshop.model.Product;
import com.oneshop.model.User;
import com.oneshop.service.CategoryService;
import com.oneshop.service.ProductService;
import com.oneshop.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

/**
 * Controller cho admin panel
 */
@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private UserService userService;
    
    private static final String UPLOAD_DIR = "src/main/resources/static/images/";
    
    /**
     * Dashboard admin
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Thống kê tổng quan
        long totalProducts = productService.countProductsByCategory(null);
        long totalCategories = categoryService.countActiveProductsByCategory(null);
        long totalUsers = userService.countActiveUsers();
        
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("totalCategories", totalCategories);
        model.addAttribute("totalUsers", totalUsers);
        
        // Sản phẩm mới nhất
        Pageable pageable = PageRequest.of(0, 5);
        List<Product> latestProducts = productService.findLatestProducts(pageable);
        model.addAttribute("latestProducts", latestProducts);
        
        return "admin/dashboard";
    }
    
    // ========== PRODUCT MANAGEMENT ==========
    
    /**
     * Danh sách sản phẩm admin
     */
    @GetMapping("/products")
    public String adminProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productService.searchProducts("", pageable);
        
        model.addAttribute("products", products);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", products.getTotalPages());
        
        return "admin/products/list";
    }
    
    /**
     * Form thêm sản phẩm
     */
    @GetMapping("/products/add")
    public String addProductForm(Model model) {
        List<Category> categories = categoryService.findAllActiveCategories();
        model.addAttribute("categories", categories);
        model.addAttribute("product", new Product());
        
        return "admin/products/form";
    }
    
    /**
     * Form sửa sản phẩm
     */
    @GetMapping("/products/edit/{id}")
    public String editProductForm(@PathVariable Long id, Model model) {
        Optional<Product> productOpt = productService.findById(id);
        if (productOpt.isPresent()) {
            List<Category> categories = categoryService.findAllActiveCategories();
            model.addAttribute("categories", categories);
            model.addAttribute("product", productOpt.get());
            return "admin/products/form";
        } else {
            return "redirect:/admin/products";
        }
    }
    
    /**
     * Lưu sản phẩm
     */
    @PostMapping("/products/save")
    public String saveProduct(
            @ModelAttribute Product product,
            @RequestParam(required = false) MultipartFile imageFile,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Xử lý upload hình ảnh
            if (imageFile != null && !imageFile.isEmpty()) {
                String fileName = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
                Path filePath = Paths.get(UPLOAD_DIR + fileName);
                Files.copy(imageFile.getInputStream(), filePath);
                product.setImageUrl("/images/" + fileName);
            }
            
            productService.createProduct(product);
            redirectAttributes.addFlashAttribute("success", "Lưu sản phẩm thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra khi lưu sản phẩm!");
        }
        
        return "redirect:/admin/products";
    }
    
    /**
     * Xóa sản phẩm
     */
    @PostMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("success", "Xóa sản phẩm thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra khi xóa sản phẩm!");
        }
        
        return "redirect:/admin/products";
    }
    
    // ========== CATEGORY MANAGEMENT ==========
    
    /**
     * Danh sách category admin
     */
    @GetMapping("/categories")
    public String adminCategories(Model model) {
        List<Category> categories = categoryService.findAllActiveCategories();
        model.addAttribute("categories", categories);
        
        return "admin/categories/list";
    }
    
    /**
     * Form thêm category
     */
    @GetMapping("/categories/add")
    public String addCategoryForm(Model model) {
        model.addAttribute("category", new Category());
        return "admin/categories/form";
    }
    
    /**
     * Form sửa category
     */
    @GetMapping("/categories/edit/{id}")
    public String editCategoryForm(@PathVariable Long id, Model model) {
        Optional<Category> categoryOpt = categoryService.findById(id);
        if (categoryOpt.isPresent()) {
            model.addAttribute("category", categoryOpt.get());
            return "admin/categories/form";
        } else {
            return "redirect:/admin/categories";
        }
    }
    
    /**
     * Lưu category
     */
    @PostMapping("/categories/save")
    public String saveCategory(
            @ModelAttribute Category category,
            RedirectAttributes redirectAttributes) {
        
        try {
            categoryService.createCategory(category);
            redirectAttributes.addFlashAttribute("success", "Lưu danh mục thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra khi lưu danh mục!");
        }
        
        return "redirect:/admin/categories";
    }
    
    /**
     * Xóa category
     */
    @PostMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("success", "Xóa danh mục thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra khi xóa danh mục!");
        }
        
        return "redirect:/admin/categories";
    }
    
    // ========== USER MANAGEMENT ==========
    
    /**
     * Danh sách user admin
     */
    @GetMapping("/users")
    public String adminUsers(Model model) {
        List<User> users = userService.findAllUsers();
        model.addAttribute("users", users);
        
        return "admin/users/list";
    }
    
    /**
     * Toggle user status
     */
    @PostMapping("/users/toggle/{id}")
    public String toggleUserStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.toggleUserStatus(id);
            redirectAttributes.addFlashAttribute("success", "Cập nhật trạng thái user thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra khi cập nhật trạng thái user!");
        }
        
        return "redirect:/admin/users";
    }
}

