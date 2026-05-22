package com.example.webdatve.model;

import jakarta.persistence.*;
import java.io.Serializable;

/**
 * KhachHang - Entity đại diện cho bảng khachhang trong database
 * implements Serializable: cần thiết để lưu object vào HttpSession
 *
 * provider: LOCAL    = đăng ký thủ công bằng email + mật khẩu
 *           FACEBOOK = đăng nhập qua Facebook OAuth
 *           GOOGLE   = đăng nhập qua Google OAuth
 */
@Entity
@Table(name = "khachhang")
public class KhachHang implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int makh; // Mã khách hàng (tự tăng)

    private String tenkh;     // Họ và tên
    private String email;     // Email (dùng để đăng nhập)
    private String matkhau;   // Mật khẩu (null nếu đăng nhập bằng Facebook/Google)
    private String sodt;      // Số điện thoại
    private String diachi;    // Địa chỉ
    private String role;      // Vai trò: USER hoặc ADMIN
    private String trangthai; // Trạng thái: ACTIVE hoặc LOCKED

    // true = đã xác minh email qua OTP hoặc qua OAuth
    private boolean emailVerified = false;

    /**
     * Nguồn đăng nhập:
     *   LOCAL    = tài khoản thủ công (email + mật khẩu)
     *   FACEBOOK = đăng nhập qua Facebook OAuth
     *   GOOGLE   = đăng nhập qua Google OAuth
     */
    @Column(nullable = false, columnDefinition = "VARCHAR(20) DEFAULT 'LOCAL'")
    private String provider = "LOCAL";

    /**
     * ID Facebook của người dùng (chỉ có khi provider = FACEBOOK).
     * unique = true: mỗi tài khoản Facebook chỉ liên kết 1 account trên hệ thống.
     */
    @Column(unique = true)
    private String facebookId; // Ví dụ: "123456789012345"

    /**
     * ID Google (sub) của người dùng (chỉ có khi provider = GOOGLE).
     * unique = true: mỗi tài khoản Google chỉ liên kết 1 account trên hệ thống.
     */
    @Column(unique = true)
    private String googleId; // Ví dụ: "108549301234567890123"

    // ===== GETTER / SETTER: emailVerified =====
    public boolean isEmailVerified() { return emailVerified; }
    public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }

    // ===== GETTER / SETTER: provider =====
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }

    // ===== GETTER / SETTER: facebookId =====
    public String getFacebookId() { return facebookId; }
    public void setFacebookId(String facebookId) { this.facebookId = facebookId; }

    // ===== GETTER / SETTER: googleId =====
    public String getGoogleId() { return googleId; }
    public void setGoogleId(String googleId) { this.googleId = googleId; }

    // ===== GETTER / SETTER: trangthai =====
    public String getTrangthai() { return trangthai; }
    public void setTrangthai(String trangthai) { this.trangthai = trangthai; }

    // ===== GETTER / SETTER: role =====
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    // ===== GETTER / SETTER: makh =====
    public int getMakh() { return makh; }
    public void setMakh(int makh) { this.makh = makh; }

    // ===== GETTER / SETTER: tenkh =====
    public String getTenkh() { return tenkh; }
    public void setTenkh(String tenkh) { this.tenkh = tenkh; }

    // ===== GETTER / SETTER: email =====
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    // ===== GETTER / SETTER: matkhau =====
    public String getMatkhau() { return matkhau; }
    public void setMatkhau(String matkhau) { this.matkhau = matkhau; }

    // ===== GETTER / SETTER: sodt =====
    public String getSodt() { return sodt; }
    public void setSodt(String sodt) { this.sodt = sodt; }

    // ===== GETTER / SETTER: diachi =====
    public String getDiachi() { return diachi; }
    public void setDiachi(String diachi) { this.diachi = diachi; }
}
