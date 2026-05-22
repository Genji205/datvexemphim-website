package com.example.webdatve.controller;

import com.example.webdatve.model.KhachHang;
import com.example.webdatve.repository.HoaDonRepository;
import com.example.webdatve.repository.KhachHangRepository;
import com.example.webdatve.repository.PhimRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    @Autowired
    private HoaDonRepository hoaDonRepo;

    @Autowired
    private KhachHangRepository userRepo; // ✅ FIX

    @Autowired
    private PhimRepository phimRepo; // ✅ FIX

    @GetMapping("/admin")
    public String adminPage(HttpSession session, Model model){

        KhachHang user = (KhachHang) session.getAttribute("user");

        // 🔐 CHECK ADMIN
        if(user == null || !"ADMIN".equals(user.getRole())){
            return "redirect:/";
        }

        // 📊 DATA DASHBOARD
        model.addAttribute("user", user);
        model.addAttribute("totalMovies", phimRepo.count());
        model.addAttribute("totalUsers", userRepo.count());
        model.addAttribute("totalTickets", hoaDonRepo.count());
        model.addAttribute("totalRevenue",
                hoaDonRepo.getTotalRevenue() == null ? 0 : hoaDonRepo.getTotalRevenue());

        return "admin/dashboard";
    }
}