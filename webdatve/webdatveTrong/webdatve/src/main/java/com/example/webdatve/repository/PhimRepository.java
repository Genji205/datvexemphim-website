package com.example.webdatve.repository;

import com.example.webdatve.model.Phim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PhimRepository extends JpaRepository<Phim, Integer> {

    // --- CÁC HÀM CŨ CỦA BẠN (Giữ lại để không lỗi cấu trúc cũ) ---
    List<Phim> findByTrangthai(boolean trangthai);
    List<Phim> findTop4ByTrangthaiOrderByMaphimDesc(boolean trangthai);

    // --- CÁC HÀM MỚI ---
    List<Phim> findByTenphimContainingIgnoreCase(String keyword);

    // Phim đang chiếu: Ngày khởi chiếu <= ngày hôm nay
    @Query("SELECT p FROM Phim p WHERE p.ngaykhoichieu <= CURRENT_DATE ORDER BY p.ngaykhoichieu DESC")
    List<Phim> getPhimDangChieu();

    // Phim sắp chiếu: Ngày khởi chiếu > ngày hôm nay
    @Query("SELECT p FROM Phim p WHERE p.ngaykhoichieu > CURRENT_DATE ORDER BY p.ngaykhoichieu ASC")
    List<Phim> getPhimSapChieu();

    // Top 4 phim đang chiếu mới nhất cho trang chủ
    @Query(value = "SELECT * FROM phim WHERE ngaykhoichieu <= CURRENT_DATE ORDER BY ngaykhoichieu DESC LIMIT 4", nativeQuery = true)
    List<Phim> getTop4DangChieu();
}