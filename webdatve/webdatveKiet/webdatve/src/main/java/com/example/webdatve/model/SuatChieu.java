package com.example.webdatve.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "suatchieu")
public class SuatChieu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int masuat;

    @Column(name = "maphim")
    private int maphim;

    @Column(name = "maphong")
    private int maphong;

    @Column(name = "thoigian_chieu") // 🔥 FIX
    private LocalDateTime thoigianChieu;

    @Column(name = "gia_ve") // 🔥 FIX
    private double giaVe;

    public PhongChieu getPhong() {
        return phong;
    }

    // getter setter giữ nguyên
    public int getMasuat() { return masuat; }
    public void setMasuat(int masuat) { this.masuat = masuat; }

    public int getMaphim() { return maphim; }
    public void setMaphim(int maphim) { this.maphim = maphim; }

    public int getMaphong() { return maphong; }
    public void setMaphong(int maphong) { this.maphong = maphong; }

    public LocalDateTime getThoigianChieu() { return thoigianChieu; }
    public void setThoigianChieu(LocalDateTime thoigianChieu) { this.thoigianChieu = thoigianChieu; }

    public double getGiaVe() { return giaVe; }
    public void setGiaVe(double giaVe) { this.giaVe = giaVe; }

    @ManyToOne
    @JoinColumn(name = "maphong", insertable = false, updatable = false)
    private PhongChieu phong;
}