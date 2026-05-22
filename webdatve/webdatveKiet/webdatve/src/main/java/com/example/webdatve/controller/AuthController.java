package com.example.webdatve.controller;

import com.example.webdatve.model.KhachHang;
import com.example.webdatve.service.AuthService;
import com.example.webdatve.service.KhachHangService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private KhachHangService service;

    // 👉 GET login page
    @GetMapping("/login")
    public String loginPage(){
        return "fragments/login";
    }

    // 👉 POST login xử lý
    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session,
                        Model model){

        KhachHang user = authService.login(email, password);

        if(user != null){
            session.setAttribute("user", user); // 🔥 QUAN TRỌNG
            return "redirect:/";
        }

        model.addAttribute("error", "Sai tài khoản hoặc mật khẩu");
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(){
        return "fragments/register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute KhachHang kh,
                           HttpSession session,
                           Model model){

        if(service.findByEmail(kh.getEmail()) != null){
            model.addAttribute("error", "Email đã tồn tại!");
            return "home";
        }

        kh.setRole("USER"); // 🔥 QUAN TRỌNG

        KhachHang saved = service.register(kh);

        session.setAttribute("user", saved);

        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session){
        session.invalidate(); // xoá session
        return "redirect:/";
    }
}