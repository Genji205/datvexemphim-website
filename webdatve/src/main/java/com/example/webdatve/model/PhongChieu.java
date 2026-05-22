package com.example.webdatve.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "phongchieu")
public class PhongChieu {

    @Id
    private int maphong;

    private String tenphong;
    private String loaiphong;

    public int getMaphong() {
        return maphong;
    }

    public String getTenphong() {
        return tenphong;
    }

    public String getLoaiphong() {
        return loaiphong;
    }
}
