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

    @Query(value = """
        SELECT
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
        WHERE (:status = '' OR h.trangthai = :status)
          AND (:keyword = '' OR COALESCE(k.tenkh, h.tenkh, 'Khách vãng lai') LIKE CONCAT('%', :keyword, '%') OR p.tenphim LIKE CONCAT('%', :keyword, '%'))
        GROUP BY h.mahd
        ORDER BY h.mahd DESC;
    """, nativeQuery = true)
    List<Object[]> searchTickets(@Param("keyword") String keyword,
                                 @Param("status") String status);

    @Query(value = "SELECT COUNT(*) FROM hoadon", nativeQuery = true)
    long countAllTickets();

    @Query(value = "SELECT COUNT(*) FROM hoadon WHERE trangthai = 'CANCELLED'", nativeQuery = true)
    long countCancelledTickets();

    @Query(value = "SELECT COUNT(*) FROM hoadon WHERE trangthai = 'SUCCESS'", nativeQuery = true)
    long countSuccessTickets();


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

    // 📅 DOANH THU THEO KHOẢNG NGÀY
    @Query(value = """
        SELECT SUM(tongtien)
        FROM hoadon
        WHERE DATE(ngaydat) BETWEEN :start AND :end
        AND trangthai = 'SUCCESS'
    """, nativeQuery = true)
    Double getRevenueBetweenDates(@Param("start") String start,
                                   @Param("end") String end);

    // 📊 DOANH THU THEO NGÀY TRONG KHOẢNG
    @Query(value = """
        SELECT DATE(ngaydat), SUM(tongtien)
        FROM hoadon
        WHERE trangthai = 'SUCCESS'
            AND DATE(ngaydat) BETWEEN :start AND :end
        GROUP BY DATE(ngaydat)
        ORDER BY DATE(ngaydat)
    """, nativeQuery = true)
    List<Object[]> getRevenuePerDayBetweenDates(@Param("start") String start,
                                                @Param("end") String end);

    // 🧾 SỐ HÓA ĐƠN THEO KHOẢNG NGÀY
    @Query(value = """
        SELECT COUNT(*)
        FROM hoadon
        WHERE DATE(ngaydat) BETWEEN :start AND :end
    """, nativeQuery = true)
    Long countBillsBetweenDates(@Param("start") String start,
                                @Param("end") String end);

    @Query(value = """
        SELECT COUNT(*)
        FROM hoadon
        WHERE trangthai = 'SUCCESS'
          AND DATE(ngaydat) BETWEEN :start AND :end
    """, nativeQuery = true)
    Long countSuccessBillsBetweenDates(@Param("start") String start,
                                       @Param("end") String end);

    @Query(value = """
        SELECT COUNT(*)
        FROM hoadon
        WHERE trangthai = 'PENDING'
          AND DATE(ngaydat) BETWEEN :start AND :end
    """, nativeQuery = true)
    Long countPendingBillsBetweenDates(@Param("start") String start,
                                       @Param("end") String end);

    @Query(value = """
        SELECT COUNT(DISTINCT COALESCE(k.tenkh, h.tenkh, 'Khách vãng lai'))
        FROM hoadon h
        LEFT JOIN khachhang k ON h.makh = k.makh
        WHERE DATE(h.ngaydat) BETWEEN :start AND :end
    """, nativeQuery = true)
    Long countDistinctCustomersBetweenDates(@Param("start") String start,
                                           @Param("end") String end);

    // 📊 HÓA ĐƠN THEO KHOẢNG NGÀY
    @Query(value = """
        SELECT 
            h.mahd,
            COALESCE(k.tenkh, h.tenkh, 'Khách vãng lai'),
            p.tenphim,
            h.tongtien,
            h.trangthai,
            h.ngaydat
        FROM hoadon h
        LEFT JOIN khachhang k ON h.makh = k.makh
        JOIN suatchieu s ON h.masuat = s.masuat
        JOIN phim p ON s.maphim = p.maphim
        WHERE DATE(h.ngaydat) BETWEEN :start AND :end
        ORDER BY h.ngaydat DESC
    """, nativeQuery = true)
    List<Object[]> getBillsBetweenDates(@Param("start") String start,
                                       @Param("end") String end);


    // 📊 10 HÓA ĐƠN MỚI NHẤT
    @Query(value = """
        SELECT 
            h.mahd,
            COALESCE(k.tenkh, h.tenkh, 'Khách vãng lai'),
            p.tenphim,
            h.tongtien,
            h.trangthai,
            h.ngaydat
        FROM hoadon h
        LEFT JOIN khachhang k ON h.makh = k.makh
        JOIN suatchieu s ON h.masuat = s.masuat
        JOIN phim p ON s.maphim = p.maphim
        ORDER BY h.ngaydat DESC
        LIMIT 10
    """, nativeQuery = true)
    List<Object[]> getRecentBills();

    // 📊 TẤT CẢ HÓA ĐƠN
    @Query(value = """
        SELECT 
            h.mahd,
            COALESCE(k.tenkh, h.tenkh, 'Khách vãng lai'),
            p.tenphim,
            h.tongtien,
            h.trangthai,
            h.ngaydat
        FROM hoadon h
        LEFT JOIN khachhang k ON h.makh = k.makh
        JOIN suatchieu s ON h.masuat = s.masuat
        JOIN phim p ON s.maphim = p.maphim
        ORDER BY h.ngaydat DESC
    """, nativeQuery = true)
    List<Object[]> getAllBills();


    // 🔥 🔥 🔥 QUAN TRỌNG: LỌC HÓA ĐƠN THEO NGÀY
    @Query(value = """
        SELECT 
            h.mahd,
            COALESCE(k.tenkh, h.tenkh, 'Khách vãng lai'),
            p.tenphim,
            h.tongtien,
            h.trangthai,
            h.ngaydat
        FROM hoadon h
        LEFT JOIN khachhang k ON h.makh = k.makh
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