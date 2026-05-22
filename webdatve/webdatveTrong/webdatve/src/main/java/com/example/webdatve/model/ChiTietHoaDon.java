package com.example.webdatve.model;

import jakarta.persistence.*;

@Entity
@Table(name = "chitiet_hoadon")
public class ChiTietHoaDon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_cthd;

    private int mahd;
    private String maghe;
    private double giave;

    public int getId_cthd() {
        return id_cthd;
    }

    public void setId_cthd(int id_cthd) {
        this.id_cthd = id_cthd;
    }

    public int getMahd() {
        return mahd;
    }

    public void setMahd(int mahd) {
        this.mahd = mahd;
    }

    public String getMaghe() {
        return maghe;
    }

    public void setMaghe(String maghe) {
        this.maghe = maghe;
    }

    public double getGiave() {
        return giave;
    }

    public void setGiave(double giave) {
        this.giave = giave;
    }
}
