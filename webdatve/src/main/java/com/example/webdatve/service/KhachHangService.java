package com.example.webdatve.service;

import com.example.webdatve.model.KhachHang;
import com.example.webdatve.repository.KhachHangRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class KhachHangService {

    @Autowired
    private KhachHangRepository repo;

    public KhachHang register(KhachHang kh){
        return repo.save(kh);
    }

    public KhachHang findByEmail(String email){
        return repo.findByEmail(email);
    }
}
