package com.example.webdatve.controller;

import com.example.webdatve.service.PhimService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

@Controller
public class HomeController {
    @Autowired
    private PhimService phimService;

    @GetMapping("/")
    public String home(Model model){

        List<String> sliderImages = List.of(
                "https://images.unsplash.com/photo-1536440136628-849c177e76a1",
                "https://images.unsplash.com/photo-1626814026160-2237a95fc5a0",
                "https://images.unsplash.com/photo-1440404653325-ab127d49abc1"
        );

        model.addAttribute("sliderImages", sliderImages);

        model.addAttribute("products", phimService.getAll());

        model.addAttribute("featured", phimService.getPhimMoiNhat());

        return "home";
    }
}
