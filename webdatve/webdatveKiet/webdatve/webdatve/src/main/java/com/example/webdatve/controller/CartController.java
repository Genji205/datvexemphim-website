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

import java.util.*;

@Controller
@RequestMapping("/cart") // tất cả API bắt đầu bằng /cart
public class CartController {

    @Autowired
    private SuatChieuService suatService; // dùng để lấy suất chiếu từ DB

    @Autowired
    private PhimService phimService; // dùng để lấy thông tin phim

    //  THÊM VÀO GIỎ
    @PostMapping("/add")
    @ResponseBody
    public Map<String, Object> addToCart(@RequestBody CartItem item, HttpSession session) {

        Map<String, Object> res = new HashMap<>();

        // Lấy giỏ hàng từ session (mỗi user có 1 giỏ riêng)
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");

        // Nếu chưa có giỏ → tạo mới
        if (cart == null) cart = new ArrayList<>();

        List<String> duplicate = new ArrayList<>();

        // CHECK TRÙNG GHẾ
        // Duyệt tất cả item đã có trong giỏ
        for (CartItem c : cart) {

            // Nếu cùng suất chiếu
            if (c.getMasuat() == item.getMasuat()) {

                // Duyệt từng ghế user vừa chọn
                for (String g : item.getSeats()) {

                    // Nếu ghế đã tồn tại → đánh dấu trùng
                    if (c.getSeats().contains(g)) {
                        duplicate.add(g);
                    }
                }
            }
        }

        // Nếu có ghế bị trùng → trả về cho frontend
        if (!duplicate.isEmpty()) {
            res.put("status", "duplicate"); // báo lỗi
            res.put("seats", duplicate);    // gửi danh sách ghế trùng
            return res;
        }

        //  CHECK CÓ SUẤT CHIẾU CHƯA
        CartItem existing = null;

        for (CartItem c : cart) {
            if (c.getMasuat() == item.getMasuat()) {
                existing = c; // đã có rồi
                break;
            }
        }

        //  LẤY DỮ LIỆU TỪ DB
        SuatChieu suat = suatService.getById(item.getMasuat());
        Phim phim = phimService.getById(suat.getMaphim());

        int gia = (int) suat.getGiaVe(); // giá vé

        // NẾU ĐÃ CÓ → GỘP GHẾ
        if (existing != null) {

            // thêm ghế mới vào danh sách cũ
            existing.getSeats().addAll(item.getSeats());

            // cập nhật lại tổng tiền
            existing.setTotal(gia * existing.getSeats().size());

        } else {
            //  TẠO ITEM MỚI

            // gán thông tin hiển thị
            item.setMovieTitle(phim.getTenphim());
            item.setPoster("/images/" + phim.getPoster());
            item.setCinema("CGV");
            item.setRoom("Rạp " + suat.getMaphong());
            item.setTime(suat.getThoigianChieu().toString());

            // tính tổng tiền
            item.setTotal(gia * item.getSeats().size());

            // thêm vào giỏ
            cart.add(item);
        }

        // Lưu lại giỏ vào session
        session.setAttribute("cart", cart);

        res.put("status", "ok"); // báo thành công
        return res;
    }

    //  HIỂN THỊ GIỎ HÀNG
    @GetMapping("")
    public String cart(HttpSession session, Model model) {

        // Lấy giỏ từ session
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");

        // debug kiểm tra
        System.out.println("CART = " + cart);

        if (cart == null) cart = new ArrayList<>();

        // Tính tổng tiền toàn giỏ
        int total = cart.stream()
                .mapToInt(CartItem::getTotal)
                .sum();

        // Gửi dữ liệu sang view
        model.addAttribute("cart", cart);
        model.addAttribute("totalCost", total);

        return "cart"; // trả về trang cart.html
    }

    //  XÓA ITEM KHỎI GIỎ
    @GetMapping("/remove")
    public String remove(@RequestParam int index, HttpSession session) {

        // Lấy giỏ từ session
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");

        // Kiểm tra hợp lệ
        if (cart != null && index < cart.size()) {

            // Xóa theo vị trí
            // index = 0 → xóa item đầu tiên
            cart.remove(index);
        }

        // Cập nhật lại session
        session.setAttribute("cart", cart);

        // quay lại trang giỏ
        return "redirect:/cart";
    }
}