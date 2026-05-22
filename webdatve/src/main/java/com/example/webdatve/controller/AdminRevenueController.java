package com.example.webdatve.controller;

import com.example.webdatve.model.SuatChieu;
import com.example.webdatve.repository.PhimRepository;
import com.example.webdatve.repository.PhongChieuRepository;
import com.example.webdatve.repository.SuatChieuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/revenue")
public class AdminRevenueController {

    @Autowired
    private SuatChieuRepository showtimeRepo;

    @Autowired
    private PhimRepository phimRepo;

    @Autowired
    private PhongChieuRepository phongRepo;

    @GetMapping("")
    public String revenue(@RequestParam(required = false) Integer movieId,
                          @RequestParam(required = false) String date,
                          Model model) {

        List<SuatChieu> allShowtimes = showtimeRepo.findAll();
        List<SuatChieu> showtimes = allShowtimes;

        if(movieId != null) {
            showtimes = showtimes.stream()
                    .filter(s -> s.getMaphim() == movieId)
                    .collect(Collectors.toList());
        }

        if(date != null && !date.isEmpty()) {
            LocalDate selectedDate = LocalDate.parse(date);
            showtimes = showtimes.stream()
                    .filter(s -> s.getThoigianChieu() != null && s.getThoigianChieu().toLocalDate().equals(selectedDate))
                    .collect(Collectors.toList());
        }

        long totalShowtimes = allShowtimes.size();
        long upcomingShowtimes = allShowtimes.stream()
                .filter(s -> s.getThoigianChieu() != null && s.getThoigianChieu().isAfter(LocalDateTime.now()))
                .count();
        long todayShowtimes = allShowtimes.stream()
                .filter(s -> s.getThoigianChieu() != null && s.getThoigianChieu().toLocalDate().equals(LocalDate.now()))
                .count();
        long movieCount = allShowtimes.stream()
                .map(SuatChieu::getMaphim)
                .distinct()
                .count();

        model.addAttribute("showtimes", showtimes);
        model.addAttribute("movies", phimRepo.findAll());
        model.addAttribute("rooms", phongRepo.findAll());
        model.addAttribute("selectedMovieId", movieId);
        model.addAttribute("selectedDate", date);
        model.addAttribute("totalShowtimes", totalShowtimes);
        model.addAttribute("upcomingShowtimes", upcomingShowtimes);
        model.addAttribute("todayShowtimes", todayShowtimes);
        model.addAttribute("movieCount", movieCount);

        return "admin/revenue";
    }

    @PostMapping("/save")
    public String saveShowtime(@RequestParam int maphim,
                               @RequestParam int maphong,
                               @RequestParam String datetime,
                               @RequestParam double giaVe) {

        SuatChieu showtime = new SuatChieu();
        showtime.setMaphim(maphim);
        showtime.setMaphong(maphong);
        showtime.setGiaVe(giaVe);
        showtime.setThoigianChieu(LocalDateTime.parse(datetime));
        showtimeRepo.save(showtime);

        return "redirect:/admin/revenue";
    }

    @GetMapping("/delete")
    public String deleteShowtime(@RequestParam int id) {
        showtimeRepo.deleteById(id);
        return "redirect:/admin/revenue";
    }
}
