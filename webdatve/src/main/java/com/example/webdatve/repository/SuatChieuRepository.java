package com.example.webdatve.repository;

import com.example.webdatve.model.SuatChieu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SuatChieuRepository extends JpaRepository<SuatChieu, Integer> {
    // Thêm dòng này vào trong SuatChieuRepository
    List<SuatChieu> findByMaphim(int maphim);
}
