package com.example.webdatve.model;

import jakarta.persistence.*;

@Entity
@Table(name = "ve")
public class Ve {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int mave;

    private String tenkh;
    private String tenphim;
    private String ghe;
    private int tongtien;

    public int getMave() {
        return mave;
    }

    public void setMave(int mave) {
        this.mave = mave;
    }

    public String getTenkh() {
        return tenkh;
    }

    public void setTenkh(String tenkh) {
        this.tenkh = tenkh;
    }

    public String getTenphim() {
        return tenphim;
    }

    public void setTenphim(String tenphim) {
        this.tenphim = tenphim;
    }

    public String getGhe() {
        return ghe;
    }

    public void setGhe(String ghe) {
        this.ghe = ghe;
    }

    public int getTongtien() {
        return tongtien;
    }

    public void setTongtien(int tongtien) {
        this.tongtien = tongtien;
    }
// getter setter
}
