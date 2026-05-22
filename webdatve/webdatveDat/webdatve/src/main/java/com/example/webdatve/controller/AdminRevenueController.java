package com.example.webdatve.controller;

import com.example.webdatve.repository.HoaDonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/revenue")
public class AdminRevenueController {

    @Autowired
    private HoaDonRepository repo;

    @GetMapping("")
    public String revenue(@RequestParam(required = false) String date,
                          @RequestParam(required = false) String status,
                          Model model){

        List<Object[]> list = repo.filterBills(
                (date == null || date.isEmpty()) ? null : date,
                (status == null || status.isEmpty()) ? null : status
        );

        Double total = 0.0;

        // 🎯 CHỈ TÍNH DOANH THU KHI SUCCESS
        if(status == null || status.isEmpty() || status.equals("SUCCESS")){

            if(date != null && !date.isEmpty()){
                total = repo.getRevenueByDate(date);
            } else {
                total = repo.getTotalRevenue();
            }
        }

        model.addAttribute("list", list);
        model.addAttribute("total", total == null ? 0 : total);

        model.addAttribute("selectedDate", date);
        model.addAttribute("selectedStatus", status);

        return "admin/revenue";
    }
}