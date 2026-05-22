package com.example.webdatve.controller;

import com.example.webdatve.model.Phim;
import com.example.webdatve.repository.PhimRepository;
import com.example.webdatve.service.PhimService;
import com.example.webdatve.service.SuatChieuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class MovieController {

    @Autowired
    private PhimService phimService;

    @Autowired
    private SuatChieuService suatService;

    @Autowired
    private PhimRepository phimRepository;

    // 🔥 LIST + SEARCH
    @GetMapping("/movies")
    public String movies(@RequestParam(required = false) String keyword, Model model){

        // luôn load 2 list
        model.addAttribute("dangChieu", phimService.getByTrangthai(1));
        model.addAttribute("sapChieu", phimService.getByTrangthai(0));

        List<Phim> list;

        if(keyword != null && !keyword.trim().isEmpty()){
            list = phimRepository.findByTenphimContainingIgnoreCase(keyword.trim());
        } else {
            list = phimRepository.findAll();
        }

        model.addAttribute("products", list);

        return "movies";
    }

    // 🔥 DETAIL
    @GetMapping("/movies/{id}")
    public String detail(@PathVariable int id, Model model){

        Phim phim = phimService.getById(id);

        if(phim == null){
            return "redirect:/movies";
        }

        model.addAttribute("phim", phim);
        model.addAttribute("suats", suatService.getByPhim(id));

        return "phim_detail";
    }
}