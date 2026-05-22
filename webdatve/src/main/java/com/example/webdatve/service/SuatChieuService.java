package com.example.webdatve.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.webdatve.model.SuatChieu;
import com.example.webdatve.repository.SuatChieuRepository;

@Service
public class SuatChieuService {
    @Autowired
    SuatChieuRepository repo;

    public List<SuatChieu> getByPhim(int maphim){
        return repo.findByMaphim(maphim);
    }
    public SuatChieu getById(int id){
        return repo.findById(id).orElse(null);
    }

}
