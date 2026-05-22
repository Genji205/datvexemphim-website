package com.example.webdatve.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.webdatve.model.Phim;
import com.example.webdatve.model.SuatChieu;
import com.example.webdatve.service.BookingService;
import com.example.webdatve.service.PhimService;
import com.example.webdatve.service.SuatChieuService;

@Controller
@RequestMapping("/movies")
public class MovieController {

    @Autowired
    private PhimService phimService;

    @Autowired
    private SuatChieuService suatChieuService;

    @Autowired
    private BookingService bookingService;

    // Fix lỗi 404 khi truy cập /movies
    @GetMapping("")
    public String index() {
        return "redirect:/movies/dang-chieu";
    }

    @GetMapping("/dang-chieu")
    public String getPhimDangChieu(Model model) {
        List<Phim> list = phimService.getPhimDangChieu();
        model.addAttribute("movies", list);
        model.addAttribute("title", "PHIM ĐANG CHIẾU");
        model.addAttribute("type", "DANG_CHIEU");
        return "movies";
    }

    @GetMapping("/sap-chieu")
    public String getPhimSapChieu(Model model) {
        List<Phim> list = phimService.getPhimSapChieu();
        model.addAttribute("movies", list);
        model.addAttribute("title", "PHIM SẮP CHIẾU");
        model.addAttribute("type", "SAP_CHIEU");
        return "movies";
    }

    @GetMapping("/detail/{id}")
    public String getMovieDetail(@PathVariable("id") int id, Model model) {
        Phim phim = phimService.getById(id);
        if (phim == null) {
            return "redirect:/movies/dang-chieu";
        }
        model.addAttribute("movie", phim);
        model.addAttribute("phim", phim);

        boolean isUpcoming = phim.getNgaykhoichieu() != null && phim.getNgaykhoichieu().isAfter(LocalDate.now());
        model.addAttribute("movieStatus", isUpcoming ? "SAP_CHIEU" : "DANG_CHIEU");

        List<SuatChieu> suats = suatChieuService.getByPhim(id);
        suats.forEach(s -> s.setSoldOut(bookingService.isSoldOut(s.getMasuat())));
        model.addAttribute("suats", suats);
        return "phim_detail";
    }

    @GetMapping("/search")
    public String searchMovies(@RequestParam("keyword") String keyword, Model model) {
        List<Phim> results = phimService.searchByName(keyword);
        model.addAttribute("movies", results);
        model.addAttribute("title", "KẾT QUẢ TÌM KIẾM: " + keyword);
        return "movies";
    }
}