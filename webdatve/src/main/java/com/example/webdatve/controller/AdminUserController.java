package com.example.webdatve.controller;

import com.example.webdatve.model.KhachHang;
import com.example.webdatve.repository.KhachHangRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    @Autowired
    private KhachHangRepository repo;

    // 📌 LIST USER
    @GetMapping("")
    public String list(@RequestParam(required = false) String keyword,
                       Model model,
                       HttpSession session){

        if(session.getAttribute("user") == null){
            return "redirect:/";
        }

        List<KhachHang> allUsers = repo.findAll().stream()
                .filter(u -> "USER".equals(u.getRole()))
                .toList();
        List<KhachHang> list = allUsers;

        if(keyword != null && !keyword.isBlank()){
            String query = keyword.trim();
            list = list.stream()
                    .filter(u -> u.getTenkh() != null && u.getTenkh().toLowerCase().contains(query.toLowerCase()))
                    .toList();
        }

        long totalUsers = allUsers.size();
        long activeUsers = allUsers.stream().filter(u -> "ACTIVE".equals(u.getTrangthai())).count();
        long lockedUsers = allUsers.stream().filter(u -> "LOCKED".equals(u.getTrangthai())).count();

        model.addAttribute("list", list);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("activeUsers", activeUsers);
        model.addAttribute("lockedUsers", lockedUsers);

        return "admin/users";
    }

    // 🔥 ĐỔI ROLE
    @GetMapping("/role/{id}")
    public String changeRole(@PathVariable int id){

        KhachHang u = repo.findById(id).orElse(null);

        if(u != null){
            if(u.getRole().equals("USER")){
                u.setRole("ADMIN");
            } else {
                u.setRole("USER");
            }
            repo.save(u);
        }

        return "redirect:/admin/users";
    }

    @GetMapping("/lock/{id}")
    public String lock(@PathVariable int id){

        KhachHang u = repo.findById(id).orElse(null);

        if(u != null){
            u.setTrangthai("LOCKED");
            repo.save(u);
        }

        return "redirect:/admin/users";
    }

    @GetMapping("/unlock/{id}")
    public String unlock(@PathVariable int id){

        KhachHang u = repo.findById(id).orElse(null);

        if(u != null){
            u.setTrangthai("ACTIVE");
            repo.save(u);
        }

        return "redirect:/admin/users";
    }

    // ❌ XÓA USER
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id, HttpSession session){

        KhachHang current = (KhachHang) session.getAttribute("user");
        KhachHang u = repo.findById(id).orElse(null);

        if(u == null) return "redirect:/admin/users";

        // ❌ không xóa chính mình
        if(current.getMakh() == u.getMakh()){
            return "redirect:/admin/users";
        }

        // ❌ không xóa admin
        if(u.getRole().equals("ADMIN")){
            return "redirect:/admin/users";
        }

        repo.deleteById(id);

        return "redirect:/admin/users";
    }
}
