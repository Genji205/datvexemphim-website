package com.example.webdatve.dto;

public class TicketDTO {

    private int id;
    private String tenkh;
    private String tenphim;
    private String ghe;
    private double tongtien;

    public TicketDTO(int id, String tenkh, String tenphim, String ghe, double tongtien) {
        this.id = id;
        this.tenkh = tenkh;
        this.tenphim = tenphim;
        this.ghe = ghe;
        this.tongtien = tongtien;
    }

    public int getId() { return id; }
    public String getTenkh() { return tenkh; }
    public String getTenphim() { return tenphim; }
    public String getGhe() { return ghe; }
    public double getTongtien() { return tongtien; }
}