package com.example.webdatve.service;

import com.example.webdatve.model.KhachHang;
import com.example.webdatve.repository.KhachHangRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private KhachHangRepository repo;

    public KhachHang login(String email, String password){
        KhachHang user = repo.findByEmail(email);

        if(user != null && user.getMatkhau().equals(password)){
            return user;
        }
        return null;
    }
}