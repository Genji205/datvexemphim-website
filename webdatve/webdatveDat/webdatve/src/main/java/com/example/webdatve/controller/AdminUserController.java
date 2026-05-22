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
                       @RequestParam(required = false) String role,
                       Model model,
                       HttpSession session){

        if(session.getAttribute("user") == null){
            return "redirect:/";
        }

        List<KhachHang> list;

        if(keyword != null && !keyword.isEmpty()){
            list = repo.findByTenkhContainingIgnoreCase(keyword);
        }
        else if(role != null && !role.isEmpty()){
            list = repo.findByRole(role);
        }
        else {
            list = repo.findAll();
        }

        model.addAttribute("list", list);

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
