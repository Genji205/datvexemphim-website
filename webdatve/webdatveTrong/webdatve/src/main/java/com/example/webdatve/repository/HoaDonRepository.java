package com.example.webdatve.repository;

import com.example.webdatve.model.HoaDon;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface HoaDonRepository extends JpaRepository<HoaDon, Integer> {

    // 🎟 LẤY VÉ (GỘP GHẾ)
    @Query(value = """
        SELECT\s
            h.mahd,
            COALESCE(k.tenkh, h.tenkh, 'Khách vãng lai'),
            p.tenphim,
            GROUP_CONCAT(c.maghe),
            SUM(c.giave),
            h.trangthai,
            h.ngaydat
        FROM hoadon h
        LEFT JOIN chitiet_hoadon c ON c.mahd = h.mahd
        LEFT JOIN khachhang k ON h.makh = k.makh
        LEFT JOIN suatchieu s ON h.masuat = s.masuat
        LEFT JOIN phim p ON s.maphim = p.maphim
        GROUP BY h.mahd
        ORDER BY h.mahd DESC;
    """, nativeQuery = true)
    List<Object[]> getAllTickets();


    // 🔁 HỦY VÉ
    @Modifying
    @Query(value = "UPDATE hoadon SET trangthai='CANCELLED' WHERE mahd = :id", nativeQuery = true)
    void cancelTicket(@Param("id") int id);


    // 💰 TỔNG DOANH THU
    @Query(value = """
        SELECT SUM(tongtien)
        FROM hoadon
        WHERE trangthai = 'SUCCESS'
    """, nativeQuery = true)
    Double getTotalRevenue();


    // 📅 DOANH THU THEO NGÀY
    @Query(value = """
        SELECT SUM(tongtien)
        FROM hoadon
        WHERE DATE(ngaydat) = :date
        AND trangthai = 'SUCCESS'
    """, nativeQuery = true)
    Double getRevenueByDate(@Param("date") String date);


    // 📊 TẤT CẢ HÓA ĐƠN
    @Query(value = """
        SELECT 
            h.mahd,
            k.tenkh,
            p.tenphim,
            h.tongtien,
            h.trangthai,
            h.ngaydat
        FROM hoadon h
        JOIN khachhang k ON h.makh = k.makh
        JOIN suatchieu s ON h.masuat = s.masuat
        JOIN phim p ON s.maphim = p.maphim
        ORDER BY h.ngaydat DESC
    """, nativeQuery = true)
    List<Object[]> getAllBills();


    // 🔥 🔥 🔥 QUAN TRỌNG: LỌC HÓA ĐƠN THEO NGÀY
    @Query(value = """
        SELECT 
            h.mahd,
            k.tenkh,
            p.tenphim,
            h.tongtien,
            h.trangthai,
            h.ngaydat
        FROM hoadon h
        JOIN khachhang k ON h.makh = k.makh
        JOIN suatchieu s ON h.masuat = s.masuat
        JOIN phim p ON s.maphim = p.maphim
        WHERE (:date IS NULL OR DATE(h.ngaydat) = :date)
        AND (:status IS NULL OR h.trangthai = :status)
        ORDER BY h.ngaydat DESC
    """, nativeQuery = true)
    List<Object[]> filterBills(@Param("date") String date,
                                  @Param("status") String status);
    List<HoaDon> findByMasuat(int masuat);

}