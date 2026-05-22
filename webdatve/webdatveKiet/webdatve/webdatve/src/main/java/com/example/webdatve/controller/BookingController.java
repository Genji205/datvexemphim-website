package com.example.webdatve.controller;

import com.example.webdatve.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/booking")
public class BookingController {

    @Autowired
    BookingService bookingService;

    @PostMapping("/dat")
    public String datVe(
            @RequestParam int makh,
            @RequestParam int masuat,
            @RequestParam List<String> ghe,
            @RequestParam double giave
    ){
        bookingService.datVe(makh, masuat, ghe, giave);
        return "redirect:/";
    }
}
