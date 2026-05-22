package com.example.webdatve.service;

import com.example.webdatve.model.SuatChieu;
import com.example.webdatve.repository.SuatChieuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SuatChieuService {
    @Autowired
    SuatChieuRepository repo;

    public List<SuatChieu> getByPhim(int maphim){
        return repo.findAll()
                .stream()
                .filter(s -> s.getMaphim() == maphim)
                .toList();
    }
    public SuatChieu getById(int id){
        return repo.findById(id).orElse(null);
    }
}
