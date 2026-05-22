package com.example.webdatve.controller;

import com.example.webdatve.model.Phim;
import com.example.webdatve.repository.PhimRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// @Controller: class xử lý request cho quản lý phim
@Controller
// @RequestMapping("/admin/movies"): tiền tố URL chung cho tất cả endpoint trong controller này
@RequestMapping("/admin/movies")
public class AdminMovieController {

    // @Autowired: Spring inject PhimRepository để dùng truy vấn cơ sở dữ liệu
    @Autowired
    private PhimRepository phimRepository;

    // 🔥 LIST
    // @GetMapping({"", "/"}): xử lý GET request cho /admin/movies và /admin/movies/
    @GetMapping({"", "/"})
    public String list(@RequestParam(required = false) String search,
                       @RequestParam(required = false) String status,
                       Model model, HttpSession session){

        // Kiểm tra đăng nhập
        if(session.getAttribute("user") == null){
            return "redirect:/";
        }

        // Lấy toàn bộ phim
        List<Phim> movies = phimRepository.findAll();

        // Lọc theo từ khóa tìm kiếm nếu có
        if(search != null && !search.isBlank()){
            String query = search.trim().toLowerCase();
            movies = movies.stream()
                    .filter(m -> m.getTenphim() != null && m.getTenphim().toLowerCase().contains(query))
                    .toList();
        }

        // Lọc theo trạng thái đang chiếu / sắp chiếu nếu có
        if(status != null && !status.isBlank()){
            boolean showing = Boolean.parseBoolean(status);
            movies = movies.stream()
                    .filter(m -> m.isTrangthai() == showing)
                    .toList();
        }

        // Tính các chỉ số tổng quan cho dashboard phim
        long totalMovies = phimRepository.count();
        long showingMovies = phimRepository.findByTrangthai(true).size();
        long upcomingMovies = phimRepository.findByTrangthai(false).size();

        // Đưa dữ liệu vào model để hiển thị template
        model.addAttribute("list", movies);
        model.addAttribute("phim", new Phim());
        model.addAttribute("search", search == null ? "" : search);
        model.addAttribute("status", status == null ? "" : status);
        model.addAttribute("totalMovies", totalMovies);
        model.addAttribute("showingMovies", showingMovies);
        model.addAttribute("upcomingMovies", upcomingMovies);

        return "admin/movies";
    }

    // 🔥 ADD
    // @PostMapping("/add"): xử lý form gửi POST để thêm phim mới
    // @ModelAttribute: ánh xạ dữ liệu form thành object Phim
    @PostMapping("/add")
    public String add(@ModelAttribute Phim phim){
        // Lưu phim mới vào CSDL
        phimRepository.save(phim);
        return "redirect:/admin/movies";
    }

    // 🔥 DELETE
    // @GetMapping("/delete/{id}"): xử lý xóa phim theo id trong URL
    // @PathVariable: lấy giá trị id từ đường dẫn
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id){
        // Xoá phim theo id
        phimRepository.deleteById(id);
        return "redirect:/admin/movies";
    }

    // 🔥 EDIT
    // @GetMapping("/edit/{id}"): xử lý vào trang sửa phim theo id
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model){

        // Lấy phim cần sửa và dữ liệu phụ để hiển thị lại màn hình danh sách
        Phim phim = phimRepository.findById(id).orElse(null);
        List<Phim> allMovies = phimRepository.findAll();
        long totalMovies = phimRepository.count();
        long showingMovies = phimRepository.findByTrangthai(true).size();
        long upcomingMovies = phimRepository.findByTrangthai(false).size();

        model.addAttribute("phim", phim);
        model.addAttribute("list", allMovies);
        model.addAttribute("search", "");
        model.addAttribute("status", "");
        model.addAttribute("totalMovies", totalMovies);
        model.addAttribute("showingMovies", showingMovies);
        model.addAttribute("upcomingMovies", upcomingMovies);

        return "admin/movies";
    }
}