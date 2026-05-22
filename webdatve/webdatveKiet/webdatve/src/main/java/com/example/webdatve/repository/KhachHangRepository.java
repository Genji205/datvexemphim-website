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
}
