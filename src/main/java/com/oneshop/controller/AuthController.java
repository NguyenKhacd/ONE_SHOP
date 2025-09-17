package com.oneshop.controller;

import com.oneshop.model.User;
import com.oneshop.service.UserService;
import com.oneshop.config.JwtConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;
import java.util.Optional;

/**
 * Controller cho authentication
 */
@Controller
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtConfig jwtConfig;
    
    /**
     * Trang đăng nhập
     */
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng!");
        }
        return "auth/login";
    }
    
    /**
     * Xử lý đăng nhập
     */
    @PostMapping("/login")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            HttpServletResponse response,
            RedirectAttributes redirectAttributes) {
        
        // Xác thực user
        if (userService.authenticateUser(username, password)) {
            Optional<User> userOpt = userService.findByUsername(username);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                
                // Tạo JWT token
                String token = jwtConfig.generateToken(username);
                
                // Lưu token vào cookie
                Cookie cookie = new Cookie("jwt_token", token);
                cookie.setHttpOnly(true);
                cookie.setPath("/");
                cookie.setMaxAge(24 * 60 * 60); // 24 hours
                response.addCookie(cookie);
                
                // Redirect theo role
                if (user.getRole() == User.UserRole.ADMIN || user.getRole() == User.UserRole.MANAGER) {
                    return "redirect:/admin/dashboard";
                } else {
                    return "redirect:/";
                }
            }
        }
        
        redirectAttributes.addAttribute("error", "true");
        return "redirect:/auth/login";
    }
    
    /**
     * Trang đăng ký
     */
    @GetMapping("/register")
    public String registerPage(Model model) {
        return "auth/register";
    }
    
    /**
     * Xử lý đăng ký
     */
    @PostMapping("/register")
    public String register(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam String fullName,
            @RequestParam(required = false) String phoneNumber,
            RedirectAttributes redirectAttributes) {
        
        // Kiểm tra password
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Mật khẩu xác nhận không khớp!");
            return "redirect:/auth/register";
        }
        
        // Kiểm tra username đã tồn tại
        if (userService.isUsernameExists(username)) {
            redirectAttributes.addFlashAttribute("error", "Tên đăng nhập đã tồn tại!");
            return "redirect:/auth/register";
        }
        
        // Kiểm tra email đã tồn tại
        if (userService.isEmailExists(email)) {
            redirectAttributes.addFlashAttribute("error", "Email đã tồn tại!");
            return "redirect:/auth/register";
        }
        
        // Tạo user mới
        User user = new User(username, email, password, fullName);
        user.setPhoneNumber(phoneNumber);
        user.setRole(User.UserRole.CUSTOMER);
        
        try {
            userService.createUser(user);
            redirectAttributes.addFlashAttribute("success", "Đăng ký thành công! Vui lòng đăng nhập.");
            return "redirect:/auth/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra khi đăng ký!");
            return "redirect:/auth/register";
        }
    }
    
    /**
     * Đăng xuất
     */
    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        // Xóa JWT cookie
        Cookie cookie = new Cookie("jwt_token", "");
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        
        return "redirect:/";
    }
    
    /**
     * Trang quên mật khẩu
     */
    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "auth/forgot-password";
    }
    
    /**
     * Xử lý quên mật khẩu
     */
    @PostMapping("/forgot-password")
    public String forgotPassword(
            @RequestParam String email,
            RedirectAttributes redirectAttributes) {
        
        Optional<User> userOpt = userService.findByEmail(email);
        if (userOpt.isPresent()) {
            // TODO: Implement email sending logic
            redirectAttributes.addFlashAttribute("success", "Hướng dẫn đặt lại mật khẩu đã được gửi đến email của bạn!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Email không tồn tại trong hệ thống!");
        }
        
        return "redirect:/auth/forgot-password";
    }
}

