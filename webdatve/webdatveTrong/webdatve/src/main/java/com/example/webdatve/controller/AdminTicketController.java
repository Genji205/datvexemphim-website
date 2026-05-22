package com.example.webdatve.controller;

import com.example.webdatve.repository.HoaDonRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Controller
@RequestMapping("/admin/tickets")
public class AdminTicketController {

    @Autowired
    private HoaDonRepository hoaDonRepo;

    @GetMapping("")
    public String list(Model model, HttpSession session){

        if(session.getAttribute("user") == null){
            return "redirect:/";
        }

        List<Object[]> list = hoaDonRepo.getAllTickets();

        model.addAttribute("list", list);

        return "admin/tickets";
    }
    @Transactional
    @GetMapping("/cancel/{id}")
    public String cancel(@PathVariable int id){

        hoaDonRepo.cancelTicket(id);

        return "redirect:/admin/tickets";
    }
}