package com.example.webdatve.controller;

import com.example.webdatve.model.CartItem;
import com.example.webdatve.model.ChiTietHoaDon;
import com.example.webdatve.model.HoaDon;
import com.example.webdatve.model.KhachHang;
import com.example.webdatve.repository.ChiTietHoaDonRepository;
import com.example.webdatve.repository.HoaDonRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    @Autowired
    private HoaDonRepository hoaDonRepo;

    @Autowired
    private ChiTietHoaDonRepository chiTietRepo;

    // 🧾 HIỂN THỊ TRANG CHECKOUT
    @GetMapping("")
    public String checkout(HttpSession session, Model model){

        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");

        if(cart == null || cart.isEmpty()){
            return "redirect:/cart";
        }

        int total = cart.stream().mapToInt(CartItem::getTotal).sum();
        KhachHang user = (KhachHang) session.getAttribute("user");

        model.addAttribute("cart", cart);
        model.addAttribute("total", total);
        model.addAttribute("user", user);

        return "checkout";
    }

    // 🔥 THANH TOÁN
    @PostMapping("/submit")
    public String submitCheckout(HttpSession session,
                                 @RequestParam String fullname,
                                 @RequestParam String email,
                                 @RequestParam String phone,
                                 @RequestParam String pay){

        KhachHang user = (KhachHang) session.getAttribute("user");
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");

        if(cart == null || cart.isEmpty()){
            return "redirect:/cart";
        }

        int total = cart.stream().mapToInt(CartItem::getTotal).sum();

        HoaDon hd = new HoaDon();

        // 👤 USER / GUEST
        if(user != null){
            hd.setMakh(user.getMakh());
            hd.setTenkh(user.getTenkh());
            hd.setEmail(user.getEmail());
            hd.setSdt(user.getSodt());
        } else {
            hd.setMakh(null);
            hd.setTenkh(fullname);
            hd.setEmail(email);
            hd.setSdt(phone);
        }

        hd.setMasuat(cart.get(0).getMasuat());
        hd.setTongtien((double) total);

        // 💰 PHƯƠNG THỨC THANH TOÁN
        if("COD".equals(pay)){
            hd.setTrangthai("PENDING");
        } else {
            hd.setTrangthai("SUCCESS");
        }

        hd.setNgaydat(new Date());

        hoaDonRepo.save(hd);

        // 🎟 LƯU GHẾ
        for(CartItem item : cart){

            int pricePerSeat = item.getTotal() / item.getSeats().size();

            for(String seat : item.getSeats()){

                String seatName;

                // 🔥 nếu là số → convert
                if(seat.matches("\\d+")){
                    int index = Integer.parseInt(seat);
                    seatName = convertSeat(index);
                } else {
                    seatName = seat; // đã là A1, B2
                }

                ChiTietHoaDon ct = new ChiTietHoaDon();
                ct.setMahd(hd.getMahd());
                ct.setMaghe(seatName);
                ct.setGiave(pricePerSeat);

                chiTietRepo.save(ct);
            }
        }

        session.removeAttribute("cart");

        return "redirect:/?success=true";
    }

    // 🔥 CONVERT GHẾ (37 → D7)
    public String convertSeat(int index){
        String[] rows = {"A","B","C","D","E"};

        int row = (index - 1) / 10;
        int col = (index - 1) % 10 + 1;

        return rows[row] + col;
    }
}