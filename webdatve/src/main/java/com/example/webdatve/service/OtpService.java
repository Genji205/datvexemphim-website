package com.example.webdatve.service;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * OtpService - Quản lý mã OTP (One-Time Password)
 *
 * Chức năng:
 * - Tạo mã OTP 6 số ngẫu nhiên
 * - Lưu tạm vào bộ nhớ (HashMap) kèm thời gian tạo
 * - Xác minh mã OTP: phải đúng VÀ còn trong thời gian hiệu lực (5 phút)
 *
 * Ghi chú: Lưu trong bộ nhớ (không dùng DB) vì OTP chỉ cần tồn tại ngắn hạn.
 */
@Service
public class OtpService {

    // Map lưu OTP theo email: key = email, value = [mã OTP, thời điểm tạo (ms)]
    private final Map<String, long[]> otpStore = new HashMap<>();

    // Thời gian hiệu lực OTP: 5 phút = 300,000 milliseconds
    private static final long OTP_EXPIRE_MS = 5 * 60 * 1000;

    /**
     * Tạo mã OTP 6 số cho email và lưu vào bộ nhớ
     *
     * @param email Email cần gửi OTP
     * @return Chuỗi mã OTP 6 số (ví dụ: "483921")
     */
    public String generateOtp(String email) {
        // Tạo số ngẫu nhiên từ 100000 đến 999999 (đảm bảo luôn có 6 chữ số)
        String otp = String.valueOf(100000 + new Random().nextInt(900000));

        // Lưu OTP kèm thời điểm tạo (System.currentTimeMillis trả về milliseconds từ 1970)
        otpStore.put(email, new long[]{Long.parseLong(otp), System.currentTimeMillis()});

        return otp;
    }

    /**
     * Xác minh mã OTP người dùng nhập
     *
     * @param email    Email cần kiểm tra
     * @param inputOtp Mã OTP người dùng nhập vào
     * @return true nếu đúng và còn hạn | false nếu sai hoặc hết hạn
     */
    public boolean verifyOtp(String email, String inputOtp) {
        // Lấy dữ liệu OTP đã lưu theo email
        long[] data = otpStore.get(email);

        // Không tìm thấy → email chưa có OTP nào được tạo
        if (data == null) return false;

        long savedOtp  = data[0]; // Mã OTP đã lưu
        long createdAt = data[1]; // Thời điểm tạo OTP

        // Kiểm tra hết hạn: nếu thời gian hiện tại - thời gian tạo > 5 phút
        if (System.currentTimeMillis() - createdAt > OTP_EXPIRE_MS) {
            otpStore.remove(email); // Xoá OTP hết hạn khỏi bộ nhớ
            return false;
        }

        // Kiểm tra mã có khớp không
        if (String.valueOf(savedOtp).equals(inputOtp.trim())) {
            otpStore.remove(email); // Xoá OTP sau khi đã dùng (không dùng lại được)
            return true;
        }

        return false;
    }
}
