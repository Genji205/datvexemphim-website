package com.example.webdatve.model;


import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "phim")
public class Phim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int maphim;

    private String tenphim;
    private int maloai; // 🔥 giữ lại

    private String daodien;

    private Integer thoiluong; // 🔥 tránh lỗi null

    private String mota;
    private String poster;

    private boolean trangthai;
    private LocalDate ngaykhoichieu; // 🔥 Thêm field này để biết khi nào phim chiếu

    // ❌ XOÁ FIELD NÀY
    // private String theloai;

    // ===== GET SET =====

    public int getMaphim() { return maphim; }
    public void setMaphim(int maphim) { this.maphim = maphim; }

    public String getTenphim() { return tenphim; }
    public void setTenphim(String tenphim) { this.tenphim = tenphim; }

    public int getMaloai() { return maloai; }
    public void setMaloai(int maloai) { this.maloai = maloai; }

    public String getDaodien() { return daodien; }
    public void setDaodien(String daodien) { this.daodien = daodien; }

    public Integer getThoiluong() { return thoiluong; }
    public void setThoiluong(Integer thoiluong) { this.thoiluong = thoiluong; }

    public String getMota() { return mota; }
    public void setMota(String mota) { this.mota = mota; }

    public String getPoster() { return poster; }
    public void setPoster(String poster) { this.poster = poster; }

    public boolean isTrangthai() { return trangthai; }
    public void setTrangthai(boolean trangthai) { this.trangthai = trangthai; }

    // Getter và Setter cho ngaykhoichieu
    public LocalDate getNgaykhoichieu() { return ngaykhoichieu; }
    public void setNgaykhoichieu(LocalDate ngaykhoichieu) { this.ngaykhoichieu = ngaykhoichieu; }
}
