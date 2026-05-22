package com.example.webdatve.service;

import com.example.webdatve.model.Phim;
import com.example.webdatve.repository.PhimRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PhimService {
    @Autowired
    PhimRepository repo;

    // --- CÁC HÀM CŨ CỦA BẠN (Giữ nguyên) ---
    public List<Phim> getAll(){
        return repo.findAll();
    }

    public Phim getById(int id){
        return repo.findById(id).orElse(null);
    }

    public List<Phim> getByTrangthai(int status){
        return repo.findByTrangthai(status == 1);
    }

    public List<Phim> getPhimMoiNhat(){
        return repo.findTop4ByTrangthaiOrderByMaphimDesc(true);
    }

    // --- CÁC HÀM THÊM VÀO CHO MOVIE CONTROLLER ---
    public List<Phim> getPhimDangChieu() {
        return repo.getPhimDangChieu();
    }

    public List<Phim> getPhimSapChieu() {
        return repo.getPhimSapChieu();
    }

    public List<Phim> searchByName(String keyword) {
        return repo.findByTenphimContainingIgnoreCase(keyword);
    }
}