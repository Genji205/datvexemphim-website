package com.example.webdatve.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Table(name = "hoadon")
public class HoaDon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int mahd;

    private Integer makh; // 🔥 phải là Integer

    private int masuat;

    private Double tongtien;

    private String trangthai;

    @Temporal(TemporalType.TIMESTAMP)
    private Date ngaydat; // 🔥 phải có

    // 🔥 THÊM MỚI (guest)
    private String tenkh;
    private String email;
    private String sdt;

    // ===== GET SET =====

    public int getMahd() { return mahd; }
    public void setMahd(int mahd) { this.mahd = mahd; }

    public Integer getMakh() { return makh; }
    public void setMakh(Integer makh) { this.makh = makh; }

    public int getMasuat() { return masuat; }
    public void setMasuat(int masuat) { this.masuat = masuat; }

    public Double getTongtien() { return tongtien; }
    public void setTongtien(Double tongtien) { this.tongtien = tongtien; }

    public String getTrangthai() { return trangthai; }
    public void setTrangthai(String trangthai) { this.trangthai = trangthai; }

    public Date getNgaydat() { return ngaydat; }
    public void setNgaydat(Date ngaydat) { this.ngaydat = ngaydat; }

    public String getTenkh() { return tenkh; }
    public void setTenkh(String tenkh) { this.tenkh = tenkh; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }
}
