package com.example.webdatve.service;

import com.example.webdatve.model.ChiTietHoaDon;
import com.example.webdatve.model.HoaDon;
import com.example.webdatve.repository.ChiTietHoaDonRepository;
import com.example.webdatve.repository.HoaDonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    HoaDonRepository hoaDonRepo;

    @Autowired
    ChiTietHoaDonRepository ctRepo;

    public void datVe(int makh, int masuat, List<String> gheList, double giaVe){

        HoaDon hd = new HoaDon();
        hd.setMakh(makh);
        hd.setMasuat(masuat);
        hd.setNgaydat(new java.util.Date());
        hd.setTongtien(giaVe * gheList.size());
        hd.setTrangthai("SUCCESS");

        hoaDonRepo.save(hd);

        for(String ghe : gheList){
            ChiTietHoaDon ct = new ChiTietHoaDon();
            ct.setMahd(hd.getMahd());
            ct.setMaghe(ghe);
            ct.setGiave(giaVe);
            ctRepo.save(ct);
        }
    }
}
