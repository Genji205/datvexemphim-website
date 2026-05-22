package com.example.webdatve.controller;

import com.example.webdatve.model.Phim;
import com.example.webdatve.repository.PhimRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/movies")
public class AdminMovieController {

    @Autowired
    private PhimRepository phimRepository;

    

    // 🔥 LIST
    @GetMapping("")
    public String list(Model model, HttpSession session){

        if(session.getAttribute("user") == null){
            return "redirect:/";
        }

        model.addAttribute("list", phimRepository.findAll());
        model.addAttribute("phim", new Phim());

        return "admin/movies";
    }

    // 🔥 ADD
    @PostMapping("/add")
    public String add(@ModelAttribute Phim phim){
        phimRepository.save(phim);
        return "redirect:/admin/movies";
    }

    // 🔥 DELETE
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id){
        phimRepository.deleteById(id);
        return "redirect:/admin/movies";
    }

    // 🔥 EDIT
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model){

        Phim phim = phimRepository.findById(id).orElse(null);

        model.addAttribute("phim", phim);
        model.addAttribute("list", phimRepository.findAll());

        return "admin/movies";
    }
}