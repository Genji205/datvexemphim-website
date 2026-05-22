package com.example.webdatve.service;

import com.example.webdatve.model.ChiTietHoaDon;
import com.example.webdatve.model.HoaDon;
import com.example.webdatve.repository.ChiTietHoaDonRepository;
import com.example.webdatve.repository.HoaDonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    private HoaDonRepository hoaDonRepo;

    @Autowired
    private ChiTietHoaDonRepository ctRepo;

    public void datVe(int makh, int masuat, List<String> gheList, double giaVe){
        HoaDon hd = new HoaDon();
        hd.setMakh(makh);
        hd.setMasuat(masuat);
        hd.setNgaydat(new java.util.Date());
        hd.setTongtien(giaVe * gheList.size());
        hd.setTrangthai("SUCCESS"); // Đánh dấu thành công để hiện ghế đỏ

        HoaDon savedHd = hoaDonRepo.save(hd);

        for(String ghe : gheList){
            ChiTietHoaDon ct = new ChiTietHoaDon();
            ct.setMahd(savedHd.getMahd());
            ct.setMaghe(ghe);
            ct.setGiave(giaVe);
            ctRepo.save(ct);
        }
    }

    public List<Integer> getGheDaDat(int masuat) {
        List<HoaDon> hoaDons = hoaDonRepo.findByMasuat(masuat);
        List<Integer> danhSachGhe = new ArrayList<>();
        for (HoaDon hd : hoaDons) {
            if ("SUCCESS".equals(hd.getTrangthai())) {
                List<ChiTietHoaDon> chiTiets = ctRepo.findByMahd(hd.getMahd());
                for (ChiTietHoaDon ct : chiTiets) {
                    try {
                        danhSachGhe.add(Integer.parseInt(ct.getMaghe()));
                    } catch (Exception e) {}
                }
            }
        }
        return danhSachGhe;
    }
    public boolean isSoldOut(int masuat) {
        // Lấy danh sách ghế đã đặt từ phương thức bạn đã viết
        List<Integer> occupied = getGheDaDat(masuat);

        // Giả sử tổng số ghế là 50
        int totalSeats = 50;

        return occupied.size() >= totalSeats;
    }
}