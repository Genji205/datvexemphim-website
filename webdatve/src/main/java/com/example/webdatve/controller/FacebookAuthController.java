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
 *  FacebookAuthController - Xử lý đăng nhập / đăng ký bằng Facebook
 * ============================================================
 *
 * Luồng hoạt động (phía client dùng Facebook JS SDK):
 *   1. User click nút "Đăng nhập bằng Facebook" trên trình duyệt
 *   2. Facebook JS SDK mở popup → user chọn tài khoản và cấp quyền
 *   3. SDK trả về accessToken → client gọi POST /auth/facebook với token đó
 *   4. Server gọi Facebook Graph API để xác minh token & lấy thông tin user
 *   5. Nếu user đã có tài khoản (trùng facebookId hoặc email) → đăng nhập
 *   6. Nếu chưa có → tạo tài khoản mới → đăng nhập luôn
 *
 * Endpoint:
 *   POST /auth/facebook   - Nhận accessToken từ JS, trả về JSON {success, redirect}
 *
 * Lưu ý bảo mật:
 *   - Không bao giờ tin tưởng dữ liệu từ client mà không xác minh với Facebook API
 *   - accessToken có thể bị giả mạo nếu không verify qua Graph API
 * ============================================================
 */
@RestController
public class FacebookAuthController {

    // Logger cho debug
    private static final Logger log = LoggerFactory.getLogger(FacebookAuthController.class);

    @Autowired
    private KhachHangRepository khachHangRepository;

    /**
     * URL Facebook Graph API để lấy thông tin user từ accessToken.
     * Các field yêu cầu: id, name, email
     * (email chỉ có nếu user đã liên kết email với Facebook)
     */
    private static final String FB_GRAPH_API =
        "https://graph.facebook.com/me?fields=id,name,email&access_token=";

    /**
     * POST /auth/facebook
     * ───────────────────────────────────────────────────────────
     * Nhận accessToken từ Facebook JS SDK sau khi user đã đăng nhập
     * thành công ở phía trình duyệt.
     *
     * @param payload   JSON body: { "accessToken": "EAAxxxx..." }
     * @param session   HttpSession để lưu user sau khi xác thực
     * @return JSON:    { "success": true,  "redirect": "/" }
     *              hoặc { "success": false, "message": "Lỗi..." }
     */
    @PostMapping("/auth/facebook")
    public ResponseEntity<Map<String, Object>> facebookLogin(
            @RequestBody Map<String, String> payload,
            HttpSession session) {

        // Kết quả trả về cho client
        Map<String, Object> result = new HashMap<>();

        // Lấy accessToken từ request body
        String accessToken = payload.get("accessToken");

        // Kiểm tra token có hợp lệ không (không được null hoặc rỗng)
        if (accessToken == null || accessToken.isBlank()) {
            result.put("success", false);
            result.put("message", "❌ Thiếu accessToken. Vui lòng thử lại.");
            return ResponseEntity.badRequest().body(result);
        }

        try {
            // ─── BƯỚC 1: Gọi Facebook Graph API để lấy thông tin user ───
            RestTemplate restTemplate = new RestTemplate();
            // Graph API trả về JSON chứa id, name, email của user Facebook
            @SuppressWarnings("unchecked")
            Map<String, Object> fbUser = restTemplate.getForObject(
                    FB_GRAPH_API + accessToken, Map.class);

            // Nếu Graph API không trả về gì → token không hợp lệ
            if (fbUser == null || fbUser.get("id") == null) {
                result.put("success", false);
                result.put("message", "❌ Xác thực Facebook thất bại. Token không hợp lệ.");
                return ResponseEntity.badRequest().body(result);
            }

            // Lấy thông tin từ Facebook profile
            String fbId    = (String) fbUser.get("id");    // ID duy nhất của Facebook
            String fbName  = (String) fbUser.get("name");  // Họ tên đầy đủ
            String fbEmail = (String) fbUser.get("email"); // Email (có thể null)

            log.info("✅ Facebook OAuth: id={}, name={}, email={}", fbId, fbName, fbEmail);

            // ─── BƯỚC 2: Tìm user trong database ───

            // Ưu tiên 1: Tìm theo facebookId (user đã từng đăng nhập Facebook)
            KhachHang user = khachHangRepository.findByFacebookId(fbId);

            if (user == null && fbEmail != null) {
                // Ưu tiên 2: Tìm theo email (user đã đăng ký thủ công cùng email đó)
                // Nếu tìm thấy → liên kết tài khoản Facebook vào account đã có
                user = khachHangRepository.findByEmail(fbEmail);
                if (user != null) {
                    // Liên kết facebookId vào account cũ để lần sau tìm nhanh hơn
                    user.setFacebookId(fbId);
                    user.setProvider("FACEBOOK");
                    khachHangRepository.save(user);
                    log.info("🔗 Đã liên kết Facebook vào account email: {}", fbEmail);
                }
            }

            // ─── BƯỚC 3: Nếu chưa có account → tạo mới ───
            if (user == null) {
                user = new KhachHang();
                user.setFacebookId(fbId);           // Lưu Facebook ID
                user.setProvider("FACEBOOK");       // Đánh dấu nguồn OAuth
                user.setTenkh(fbName != null ? fbName : "Facebook User"); // Tên từ Facebook
                user.setEmail(fbEmail);             // Email (có thể null nếu FB không cung cấp)
                user.setMatkhau(null);              // Không có mật khẩu (đăng nhập qua OAuth)
                user.setRole("USER");               // Role mặc định
                user.setTrangthai("ACTIVE");        // Kích hoạt ngay (không cần OTP)
                user.setEmailVerified(fbEmail != null); // Coi như đã xác minh nếu có email

                user = khachHangRepository.save(user);
                log.info("🆕 Tạo tài khoản mới từ Facebook: id={}, email={}", fbId, fbEmail);
            }

            // ─── BƯỚC 4: Kiểm tra tài khoản có bị khóa không ───
            if ("LOCKED".equals(user.getTrangthai())) {
                result.put("success", false);
                result.put("message", "❌ Tài khoản của bạn đã bị khóa. Vui lòng liên hệ hỗ trợ.");
                return ResponseEntity.ok(result);
            }

            // ─── BƯỚC 5: Tạo session đăng nhập ───
            session.setAttribute("user", user); // Lưu user vào session (giống đăng nhập thường)
            log.info("🎉 Đăng nhập Facebook thành công: makh={}, tenkh={}", user.getMakh(), user.getTenkh());

            // Trả về thành công kèm URL redirect
            result.put("success", true);
            result.put("redirect", "/");     // Chuyển về trang chủ sau khi đăng nhập
            result.put("name", user.getTenkh()); // Trả về tên user cho client hiển thị

        } catch (Exception e) {
            // Xử lý lỗi kết nối hoặc lỗi không mong đợi
            log.error("❌ Lỗi Facebook OAuth: {}", e.getMessage());
            result.put("success", false);
            result.put("message", "❌ Đã xảy ra lỗi khi xác thực Facebook. Vui lòng thử lại.");
            return ResponseEntity.internalServerError().body(result);
        }

        return ResponseEntity.ok(result);
    }
}
