package com.example.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    // Trang đăng nhập
    @GetMapping("/login")
    public String login(Model model, Authentication authentication) {
        // Nếu user đã đăng nhập, chuyển hướng đến trang upload
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/";
        }
        return "login";
    }

    // Trang đăng ký
    @GetMapping("/register")
    public String register(Model model, Authentication authentication) {
        // Nếu user đã đăng nhập, chuyển hướng đến trang upload
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/";
        }
        return "register";
    }

    // Xử lý đăng ký
    @PostMapping("/register")
    public String handleRegister(
            @RequestParam("username") String username,
            @RequestParam("email") String email,
            @RequestParam("fullName") String fullName,
            @RequestParam("password") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            Model model) {

        // Kiểm tra input không được trống
        if (username.isEmpty() || email.isEmpty() || fullName.isEmpty() || password.isEmpty()) {
            model.addAttribute("error", "Vui lòng điền đầy đủ thông tin!");
            return "register";
        }

        // Kiểm tra email hợp lệ
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            model.addAttribute("error", "Email không hợp lệ!");
            return "register";
        }

        // Kiểm tra password >= 6 ký tự
        if (password.length() < 6) {
            model.addAttribute("error", "Mật khẩu phải có ít nhất 6 ký tự!");
            return "register";
        }

        // Đăng ký user
        if (userService.registerUser(username, email, fullName, password, confirmPassword)) {
            model.addAttribute("success", "Đăng ký thành công! Vui lòng đăng nhập.");
            return "register";
        } else {
            // Kiểm tra lỗi cụ thể
            if (userService.findByUsername(username).isPresent()) {
                model.addAttribute("error", "Tên đăng nhập đã tồn tại!");
            } else if (!password.equals(confirmPassword)) {
                model.addAttribute("error", "Mật khẩu xác nhận không khớp!");
            } else {
                model.addAttribute("error", "Email đã được sử dụng hoặc lỗi không xác định!");
            }
            return "register";
        }
    }

    // Trang lỗi không có quyền truy cập
    @GetMapping("/403")
    public String accessDenied() {
        return "403";
    }
}
