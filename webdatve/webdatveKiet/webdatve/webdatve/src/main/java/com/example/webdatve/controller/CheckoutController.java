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
import java.util.Optional;

@Controller
@RequestMapping("/checkout") // tất cả API bắt đầu bằng /checkout
public class CheckoutController {

    @Autowired
    private HoaDonRepository hoaDonRepo; // xử lý bảng hóa đơn

    @Autowired
    private ChiTietHoaDonRepository chiTietRepo; // xử lý bảng chi tiết hóa đơn

    //TRANG THANH TOÁN
    @GetMapping("")
    public String checkout(HttpSession session, Model model) {

        // Lấy giỏ vé từ session (đã lưu khi user chọn ghế)
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");

        // Nếu giỏ trống → quay về giỏ hàng
        if (cart == null || cart.isEmpty()) {
            return "redirect:/cart";
        }

        // Tính tổng tiền toàn bộ giỏ
        int total = cart.stream().mapToInt(CartItem::getTotal).sum();

        // Lấy thông tin user (nếu đã đăng nhập)
        KhachHang user = (KhachHang) session.getAttribute("user");

        // Gửi dữ liệu sang view
        model.addAttribute("cart", cart);
        model.addAttribute("total", total);
        model.addAttribute("user", user);

        return "checkout"; // trả về trang checkout.html
    }

    // ===================== TRANG THÀNH CÔNG =====================
    @GetMapping("/success")
    public String success(@RequestParam int invoiceId, HttpSession session, Model model) {

        // Tìm hóa đơn theo id
        Optional<HoaDon> hoaDonOpt = hoaDonRepo.findById(invoiceId);

        // Nếu không tồn tại → về trang chủ
        if (hoaDonOpt.isEmpty()) {
            return "redirect:/";
        }

        HoaDon hoaDon = hoaDonOpt.get();

        // Lấy user hiện tại
        KhachHang user = (KhachHang) session.getAttribute("user");

        // Lấy hóa đơn vừa thanh toán gần nhất (để kiểm tra quyền)
        Integer lastInvoiceId = (Integer) session.getAttribute("lastInvoiceId");

        //  KIỂM TRA QUYỀN
        boolean canView =
                // chính user vừa thanh toán
                (lastInvoiceId != null && lastInvoiceId == invoiceId)

                        // hoặc admin / chủ hóa đơn
                        || (user != null &&
                        ("ADMIN".equalsIgnoreCase(user.getRole())
                                || (hoaDon.getMakh() != null && hoaDon.getMakh() == user.getMakh())));

        // Nếu không có quyền → chặn
        if (!canView) {
            return "redirect:/";
        }

        // Gửi dữ liệu sang view
        model.addAttribute("invoiceId", invoiceId);
        model.addAttribute("hoaDon", hoaDon);

        return "checkout_success";
    }

    //  XỬ LÝ THANH TOÁN
    @PostMapping("/submit")
    public String submitCheckout(HttpSession session,
                                 @RequestParam String fullname,
                                 @RequestParam String email,
                                 @RequestParam String phone,
                                 @RequestParam String pay) {

        // Lấy user (nếu có)
        KhachHang user = (KhachHang) session.getAttribute("user");

        // Lấy giỏ vé
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");

        // Nếu giỏ trống → quay lại
        if (cart == null || cart.isEmpty()) {
            return "redirect:/cart";
        }

        // ================= CHUẨN HÓA DỮ LIỆU =================
        String normalizedFullname = fullname == null ? "" : fullname.trim();
        String normalizedPhone = phone == null ? "" : phone.trim();

        // Nếu thiếu thông tin → báo lỗi
        if (isBlank(normalizedFullname) || isBlank(normalizedPhone)) {
            return "redirect:/checkout?error=missing-info";
        }

        //  TÍNH TỔNG TIỀN
        int total = cart.stream().mapToInt(CartItem::getTotal).sum();

        //  TẠO HÓA ĐƠN
        HoaDon hd = new HoaDon();

        if (user != null) {
            // Nếu đã đăng nhập → gắn với tài khoản
            hd.setMakh(user.getMakh());
            hd.setTenkh(normalizedFullname);
            hd.setEmail(user.getEmail());
            hd.setSdt(normalizedPhone);
        } else {
            // Khách vãng lai
            hd.setMakh(null);
            hd.setTenkh(normalizedFullname);
            hd.setEmail(email);
            hd.setSdt(normalizedPhone);
        }

        // Lấy suất chiếu từ item đầu tiên
        hd.setMasuat(cart.get(0).getMasuat());

        // Tổng tiền
        hd.setTongtien((double) total);

        // Trạng thái thanh toán
        hd.setTrangthai("COD".equals(pay) ? "PENDING" : "SUCCESS");

        // Ngày đặt
        hd.setNgaydat(new Date());

        // Lưu hóa đơn trước để lấy ID
        hoaDonRepo.save(hd);

        // ================= LƯU CHI TIẾT GHẾ =================
        for (CartItem item : cart) {

            // Giá mỗi ghế
            int pricePerSeat = item.getTotal() / item.getSeats().size();

            for (String seat : item.getSeats()) {

                // Convert ghế (1 → A1)
                String seatName = seat.matches("\\d+")
                        ? convertSeat(Integer.parseInt(seat))
                        : seat;

                // Tạo chi tiết hóa đơn
                ChiTietHoaDon ct = new ChiTietHoaDon();
                ct.setMahd(hd.getMahd());
                ct.setMaghe(seatName);
                ct.setGiave(pricePerSeat);

                chiTietRepo.save(ct);
            }
        }

        //  DỌN SESSION
        session.removeAttribute("cart"); // xóa giỏ
        session.setAttribute("lastInvoiceId", hd.getMahd()); // lưu id vừa tạo

        // chuyển sang trang thành công
        return "redirect:/checkout/success?invoiceId=" + hd.getMahd();
    }

    //  CHUYỂN GHẾ
    public String convertSeat(int index) {
        String[] rows = {"A", "B", "C", "D", "E"};
        int row = (index - 1) / 10;
        int col = (index - 1) % 10 + 1;
        return rows[row] + col;
    }

    // CHECK RỖNG
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}