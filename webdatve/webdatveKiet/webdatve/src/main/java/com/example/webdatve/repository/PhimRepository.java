package com.example.webdatve.repository;

import com.example.webdatve.model.Phim;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PhimRepository extends JpaRepository<Phim, Integer> {
    List<Phim> findByTrangthai(boolean trangthai);
    List<Phim> findTop4ByTrangthaiOrderByMaphimDesc(boolean trangthai);
    List<Phim> findByTenphimContainingIgnoreCase(String keyword);
}
