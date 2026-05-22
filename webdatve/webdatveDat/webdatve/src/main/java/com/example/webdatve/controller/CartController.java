package com.example.webdatve.controller;

import com.example.webdatve.model.CartItem;
import com.example.webdatve.model.Phim;
import com.example.webdatve.model.SuatChieu;
import com.example.webdatve.service.PhimService;
import com.example.webdatve.service.SuatChieuService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private SuatChieuService suatService;

    @Autowired
    private PhimService phimService;

    // thêm vào giỏ
    @PostMapping("/add")
    @ResponseBody
    public Map<String, Object> addToCart(@RequestBody CartItem item, HttpSession session){

        Map<String, Object> res = new HashMap<>();

        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if(cart == null) cart = new ArrayList<>();

        List<String> duplicate = new ArrayList<>();

        // 🔥 1. CHECK TRÙNG GHẾ
        for(CartItem c : cart){
            if(c.getMasuat() == item.getMasuat()){
                for(String g : item.getSeats()){
                    if(c.getSeats().contains(g)){
                        duplicate.add(g);
                    }
                }
            }
        }

        if(!duplicate.isEmpty()){
            res.put("status", "duplicate");
            res.put("seats", duplicate);
            return res;
        }

        // 🔥 2. KIỂM TRA CÓ ITEM CÙNG SUẤT CHIẾU KHÔNG
        CartItem existing = null;

        for(CartItem c : cart){
            if(c.getMasuat() == item.getMasuat()){
                existing = c;
                break;
            }
        }

        // 🔥 LẤY DATA DB
        SuatChieu suat = suatService.getById(item.getMasuat());
        Phim phim = phimService.getById(suat.getMaphim());

        int gia = (int) suat.getGiaVe();

        // 🚀 3. NẾU ĐÃ CÓ → GỘP GHẾ
        if(existing != null){

            existing.getSeats().addAll(item.getSeats());

            // 🔥 cập nhật lại tổng tiền
            existing.setTotal(gia * existing.getSeats().size());

        } else {
            // 🚀 4. NẾU CHƯA CÓ → TẠO MỚI

            item.setMovieTitle(phim.getTenphim());
            item.setPoster("/images/" + phim.getPoster());
            item.setCinema("CGV");
            item.setRoom("Rạp " + suat.getMaphong());
            item.setTime(suat.getThoigianChieu().toString());

            item.setTotal(gia * item.getSeats().size());

            cart.add(item);
        }

        session.setAttribute("cart", cart);

        res.put("status", "ok");
        return res;
    }

    // trang cart
    @GetMapping("")
    public String cart(HttpSession session, Model model){

        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");

        System.out.println("CART = " + cart); // 👈 thêm dòng này

        if(cart == null) cart = new ArrayList<>();

        int total = cart.stream().mapToInt(CartItem::getTotal).sum();

        model.addAttribute("cart", cart);
        model.addAttribute("totalCost", total);

        return "cart";
    }

    @GetMapping("/remove")
    public String remove(@RequestParam int index, HttpSession session){

        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");

        if(cart != null && index < cart.size()){
            cart.remove(index);
        }

        session.setAttribute("cart", cart);

        return "redirect:/cart";
    }
}