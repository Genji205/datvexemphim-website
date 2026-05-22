package com.example.webdatve.repository;

import com.example.webdatve.model.KhachHang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KhachHangRepository extends JpaRepository<KhachHang, Integer> {

    Optional<KhachHang> findByEmailAndMatkhau(String email, String matkhau);
    KhachHang findByEmail(String email);

    List<KhachHang> findByTenkhContainingIgnoreCase(String keyword);

    List<KhachHang> findByRole(String role);

    /**
     * Tìm tài khoản theo Facebook ID.
     * Dùng khi user đăng nhập lại bằng Facebook để không tạo account trùng.
     */
    KhachHang findByFacebookId(String facebookId);

    /**
     * Tìm tài khoản theo Google ID (sub).
     * Dùng khi user đăng nhập lại bằng Google để không tạo account trùng.
     */
    KhachHang findByGoogleId(String googleId);
}

