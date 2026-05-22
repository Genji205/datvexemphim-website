package com.example.webdatve.controller;

import com.example.webdatve.model.KhachHang;
import com.example.webdatve.repository.KhachHangRepository;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * ============================================================
 *  GoogleAuthController - Xử lý đăng nhập / đăng ký bằng Google
 * ============================================================
 *
 * Luồng hoạt động (phía client dùng Google Identity Services):
 *   1. User click "Đăng nhập bằng Google" → Google OAuth popup mở
 *   2. User chọn tài khoản Google → nhận accessToken
 *   3. Client gọi POST /auth/google với accessToken đó
 *   4. Server gọi Google UserInfo API để xác minh & lấy thông tin
 *   5. Tìm user theo googleId → đăng nhập / tạo mới nếu chưa có
 *   6. Tạo session → trả về {success: true, redirect: "/"}
 *
 * Endpoint:
 *   POST /auth/google  →  Nhận accessToken từ client, trả JSON {success, redirect}
 * ============================================================
 */
@RestController
public class GoogleAuthController {

    private static final Logger log = LoggerFactory.getLogger(GoogleAuthController.class);

    @Autowired
    private KhachHangRepository khachHangRepository;

    /**
     * Google UserInfo API - dùng accessToken để lấy thông tin user.
     * Trả về JSON chứa: sub (ID), name, email, picture.
     */
    private static final String GOOGLE_USERINFO_API =
        "https://www.googleapis.com/oauth2/v3/userinfo";

    /**
     * POST /auth/google
     * ─────────────────────────────────────────────────────────────
     * Nhận accessToken từ Google OAuth2 Token Client (JS phía client).
     *
     * @param payload   JSON body: { "accessToken": "ya29.xxxx..." }
     * @param session   HttpSession để lưu user sau khi xác thực
     * @return JSON:    { "success": true,  "redirect": "/" }
     *              hoặc { "success": false, "message": "Lỗi..." }
     */
    @PostMapping("/auth/google")
    public ResponseEntity<Map<String, Object>> googleLogin(
            @RequestBody Map<String, String> payload,
            HttpSession session) {

        Map<String, Object> result = new HashMap<>();

        // Lấy accessToken từ request body
        String accessToken = payload.get("accessToken");

        // Kiểm tra token hợp lệ cơ bản
        if (accessToken == null || accessToken.isBlank()) {
            result.put("success", false);
            result.put("message", "❌ Thiếu accessToken. Vui lòng thử lại.");
            return ResponseEntity.badRequest().body(result);
        }

        try {
            // ─── BƯỚC 1: Gọi Google UserInfo API để xác minh token ───
            RestTemplate restTemplate = new RestTemplate();

            // Phải gửi token trong header Authorization: Bearer <token>
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.set("Authorization", "Bearer " + accessToken);
            org.springframework.http.HttpEntity<Void> entity =
                new org.springframework.http.HttpEntity<>(headers);

            @SuppressWarnings("unchecked")
            Map<String, Object> googleUser = restTemplate.exchange(
                GOOGLE_USERINFO_API,
                org.springframework.http.HttpMethod.GET,
                entity,
                Map.class
            ).getBody();

            // Kiểm tra kết quả hợp lệ
            if (googleUser == null || googleUser.get("sub") == null) {
                result.put("success", false);
                result.put("message", "❌ Xác thực Google thất bại. Token không hợp lệ.");
                return ResponseEntity.badRequest().body(result);
            }

            // Lấy thông tin từ Google profile
            String googleId   = (String) googleUser.get("sub");   // ID duy nhất của Google
            String name       = (String) googleUser.get("name");  // Họ tên đầy đủ
            String email      = (String) googleUser.get("email"); // Email (luôn có với Google)
            Boolean verified  = (Boolean) googleUser.get("email_verified"); // Email đã xác minh?

            log.info("✅ Google OAuth: sub={}, name={}, email={}", googleId, name, email);

            // ─── BƯỚC 2: Tìm user trong database ───

            // Ưu tiên 1: Tìm theo googleId (đã từng đăng nhập Google)
            KhachHang user = khachHangRepository.findByGoogleId(googleId);

            if (user == null && email != null) {
                // Ưu tiên 2: Tìm theo email (có thể đã đăng ký thủ công cùng email)
                user = khachHangRepository.findByEmail(email);
                if (user != null) {
                    // Liên kết Google vào account hiện có
                    user.setGoogleId(googleId);
                    user.setProvider("GOOGLE");
                    khachHangRepository.save(user);
                    log.info("🔗 Đã liên kết Google vào account email: {}", email);
                }
            }

            // ─── BƯỚC 3: Chưa có account → Tạo mới ───
            if (user == null) {
                user = new KhachHang();
                user.setGoogleId(googleId);                         // Lưu Google ID
                user.setProvider("GOOGLE");                         // Đánh dấu nguồn OAuth
                user.setTenkh(name != null ? name : "Google User");// Tên từ Google
                user.setEmail(email);                               // Email từ Google
                user.setMatkhau(null);                              // Không có mật khẩu
                user.setRole("USER");                               // Role mặc định
                user.setTrangthai("ACTIVE");                        // Kích hoạt ngay
                user.setEmailVerified(Boolean.TRUE.equals(verified)); // Đã xác minh email

                user = khachHangRepository.save(user);
                log.info("🆕 Tạo tài khoản mới từ Google: sub={}, email={}", googleId, email);
            }

            // ─── BƯỚC 4: Kiểm tra tài khoản có bị khóa không ───
            if ("LOCKED".equals(user.getTrangthai())) {
                result.put("success", false);
                result.put("message", "❌ Tài khoản đã bị khóa. Vui lòng liên hệ hỗ trợ.");
                return ResponseEntity.ok(result);
            }

            // ─── BƯỚC 5: Tạo session đăng nhập ───
            session.setAttribute("user", user);
            log.info("🎉 Đăng nhập Google thành công: makh={}, tenkh={}", user.getMakh(), user.getTenkh());

            result.put("success", true);
            result.put("redirect", "/");
            result.put("name", user.getTenkh());

        } catch (Exception e) {
            log.error("❌ Lỗi Google OAuth: {}", e.getMessage());
            result.put("success", false);
            result.put("message", "❌ Đã xảy ra lỗi khi xác thực Google. Vui lòng thử lại.");
            return ResponseEntity.internalServerError().body(result);
        }

        return ResponseEntity.ok(result);
    }
}
