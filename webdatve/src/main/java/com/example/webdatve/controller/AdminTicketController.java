package com.example.webdatve.controller;

import com.example.webdatve.repository.HoaDonRepository;
import com.example.webdatve.service.TicketService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// @Controller: class xử lý request cho quản lý vé
@Controller
// @RequestMapping("/admin/tickets"): tiền tố URL chung cho tất cả endpoint trong controller này
@RequestMapping("/admin/tickets")
public class AdminTicketController {

    // @Autowired: Spring inject repository và service cần thiết
    @Autowired
    private HoaDonRepository hoaDonRepo;

    @Autowired
    private TicketService ticketService;

    // @GetMapping({"", "/"}): xử lý GET request cho /admin/tickets và /admin/tickets/
    @GetMapping({"", "/"})
    public String list(Model model, HttpSession session,
                       // @RequestParam(name = "search"): lấy tham số search từ query string
                       @RequestParam(name = "search", required = false) String search,
                       // @RequestParam(name = "status"): lấy tham số status từ query string
                       @RequestParam(name = "status", required = false) String status){

        // Kiểm tra đăng nhập admin
        if(session.getAttribute("user") == null){
            return "redirect:/";
        }

        // Chuẩn hóa giá trị tìm kiếm và trạng thái
        search = (search == null) ? "" : search.trim();
        status = (status == null) ? "" : status.trim();

        // Lấy danh sách hoá đơn theo bộ lọc tìm kiếm và trạng thái
        List<Object[]> list = hoaDonRepo.searchTickets(search, status);

        // Tổng số liệu thống kê vé
        long totalTickets = hoaDonRepo.countAllTickets();
        long cancelledTickets = hoaDonRepo.countCancelledTickets();
        long successTickets = hoaDonRepo.countSuccessTickets();
        Double totalRevenue = hoaDonRepo.getTotalRevenue();

        // Truyền dữ liệu vào view
        model.addAttribute("search", search);
        model.addAttribute("status", status);
        model.addAttribute("list", list);
        model.addAttribute("totalTickets", totalTickets);
        model.addAttribute("cancelledTickets", cancelledTickets);
        model.addAttribute("successTickets", successTickets);
        model.addAttribute("totalRevenue", totalRevenue == null ? 0.0 : totalRevenue);

        return "admin/tickets";
    }


    // @GetMapping("/cancel/{id}"): xử lý hủy vé theo id
    // @PathVariable: lấy giá trị id trực tiếp từ đường dẫn
    @GetMapping("/cancel/{id}")
    public String cancel(@PathVariable int id){

        // Gọi service để đổi trạng thái hoá đơn thành HỦY
        ticketService.cancelTicket(id);

        return "redirect:/admin/tickets";
    }
}