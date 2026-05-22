package com.example.webdatve.controller;

import com.example.webdatve.model.CartItem;
import com.example.webdatve.model.Phim;
import com.example.webdatve.model.SuatChieu;
import com.example.webdatve.service.BookingService;
import com.example.webdatve.service.PhimService;
import com.example.webdatve.service.SuatChieuService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/booking")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private SuatChieuService suatService;

    @Autowired
    private PhimService phimService;

    @PostMapping("/dat")
    public String datVe(
            @RequestParam int makh,
            @RequestParam int masuat,
            @RequestParam List<String> ghe,
            @RequestParam double giave,
            HttpSession session
    ){
        // 1. Lưu vào Database (Để xử lý ghế đỏ vĩnh viễn)
        bookingService.datVe(makh, masuat, ghe, giave);

        // 2. Lưu vào Session (Để hiển thị ở trang /cart)
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if(cart == null) cart = new ArrayList<>();

        SuatChieu suat = suatService.getById(masuat);
        if (suat != null) {
            Phim phim = phimService.getById(suat.getMaphim());

            CartItem item = new CartItem();
            item.setMasuat(masuat);
            item.setSeats(ghe);
            item.setMovieTitle(phim.getTenphim());
            item.setPoster("/images/" + phim.getPoster());
            item.setCinema("CGV Cinema");
            item.setRoom("Phòng chiếu " + suat.getMaphong());
            item.setTime(suat.getThoigianChieu().toString());
            item.setTotal((int)giave * ghe.size());

            cart.add(item);
            session.setAttribute("cart", cart);
        }

        // Sau khi xong, chuyển hướng sang trang giỏ hàng
        return "redirect:/cart";
    }

    // API hỗ trợ JS lấy danh sách ghế đã bán
    @GetMapping("/get-occupied-seats")
    @ResponseBody
    public List<Integer> getOccupiedSeats(@RequestParam("maSuat") int masuat) {
        return bookingService.getGheDaDat(masuat);
    }
}