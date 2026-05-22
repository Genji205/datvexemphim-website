package com.example.webdatve.controller;

import com.example.webdatve.model.KhachHang;
import com.example.webdatve.service.AuthService;
import com.example.webdatve.service.EmailService;
import com.example.webdatve.service.KhachHangService;
import com.example.webdatve.service.OtpService;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * AuthController - Xử lý toàn bộ luồng Đăng ký / Đăng nhập / Đăng xuất
 *
 * Luồng ĐĂNG NHẬP:
 * 1. GET /login → Hiện form đăng nhập
 * 2. POST /login → Kiểm tra email + mật khẩu → gửi OTP qua email
 * 3. GET /verify-otp → Hiện form nhập OTP (sau đăng nhập)
 * 4. POST /verify-otp → Xác minh OTP → tạo session → vào trang chủ
 *
 * Luồng ĐĂNG KÝ:
 * 1. GET /register → Hiện form đăng ký
 * 2. POST /register → Kiểm tra email trùng → gửi OTP qua email
 * 3. GET /verify-register-otp → Hiện form nhập OTP (sau đăng ký)
 * 4. POST /verify-register-otp → Xác minh OTP → lưu user vào DB → đăng nhập
 * luôn
 */
@Controller
public class AuthController {

    // Logger để in thông tin ra console (dùng khi debug)
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService; // Kiểm tra thông tin đăng nhập

    @Autowired
    private KhachHangService service; // CRUD khách hàng

    @Autowired
    private OtpService otpService; // Tạo và xác minh OTP

    @Autowired
    private EmailService emailService; // Gửi email OTP

    /**
     * Helper: Gửi OTP qua email, nếu thất bại thì in OTP ra console để test.
     *
     * LÝ DO CATCH Exception (không chỉ MessagingException):
     * - MessagingException: lỗi giao thức SMTP (checked exception từ javax.mail)
     * - MailAuthenticationException: sai username/password Gmail (RuntimeException
     * của Spring)
     * - MailSendException: lỗi gửi (RuntimeException của Spring)
     * → Phải catch Exception để bắt tất cả loại lỗi, tránh crash trang với HTTP 500
     *
     * @return true luôn (cho phép tiếp tục luồng OTP ngay cả khi mail chưa cấu
     *         hình)
     */
    private boolean sendOtp(String email, String otp) {
        System.out.println("\n========================================================");
        System.out.println("======> MÃ OTP CỦA BẠN LÀ: " + otp + " <======");
        System.out.println("========================================================\n");
        try {
            emailService.sendOtpEmail(email, otp);
            log.info("✅ Đã gửi OTP email đến: {}", email);
            return true;
        } catch (Exception e) {
            // ⚠️ Gmail chưa cấu hình hoặc sai App Password → in OTP ra console để test
            // Khi đã điền Gmail + App Password thật thì xoá log này
            log.warn("⚠️  Email chưa cấu hình ({}) - OTP cho {} là: [{}] (chỉ dùng để test!)",
                    e.getClass().getSimpleName(), email, otp);
            return true; // Vẫn cho tiếp tục luồng OTP
        }
    }

    @org.springframework.beans.factory.annotation.Value("${facebook.app.id:YOUR_FACEBOOK_APP_ID}")
    private String fbAppId;

    @org.springframework.beans.factory.annotation.Value("${google.client.id:YOUR_GOOGLE_CLIENT_ID}")
    private String googleClientId;

    // ================================================================
    // ĐĂNG NHẬP
    // ================================================================

    /**
     * BƯỚC 1 (LOGIN): Hiển thị trang đăng nhập
     */
    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("fbAppId", fbAppId);
        model.addAttribute("googleClientId", googleClientId);
        return "fragments/login"; // → templates/fragments/login.html
    }

    /**
     * BƯỚC 2 (LOGIN): Nhận form đăng nhập, kiểm tra tài khoản, gửi OTP
     */
    @PostMapping("/login")
    public String login(@RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        // Kiểm tra email + mật khẩu trong database
        KhachHang user = authService.login(email, password);

        if (user != null) {
            // Tài khoản đúng → tạo OTP 6 số
            String otp = otpService.generateOtp(email);

            // Gửi OTP qua email (nếu chưa cấu hình Gmail → in ra console để test)
            sendOtp(email, otp);

            // Lưu email tạm vào session để dùng ở bước xác minh OTP tiếp theo
            session.setAttribute("pendingLoginEmail", email);

            // Chuyển sang trang nhập OTP
            return "redirect:/verify-otp";
        }

        // Sai tài khoản/mật khẩu → hiện thông báo lỗi
        model.addAttribute("error", "❌ Sai email hoặc mật khẩu. Vui lòng thử lại.");
        model.addAttribute("fbAppId", fbAppId);
        model.addAttribute("googleClientId", googleClientId);
        return "fragments/login";
    }

    /**
     * BƯỚC 3 (LOGIN): Hiển thị trang nhập OTP sau đăng nhập
     */
    @GetMapping("/verify-otp")
    public String verifyOtpPage(HttpSession session, Model model) {
        // Lấy email đã lưu ở bước trước
        String email = (String) session.getAttribute("pendingLoginEmail");

        // Nếu không có session → người dùng truy cập trực tiếp → quay lại login
        if (email == null)
            return "redirect:/login";

        model.addAttribute("email", email); // Hiện email trên trang
        model.addAttribute("formAction", "/verify-otp"); // URL submit OTP
        model.addAttribute("pageTitle", "Xác minh đăng nhập");
        return "verify-otp"; // → templates/verify-otp.html
    }

    /**
     * BƯỚC 4 (LOGIN): Nhận OTP, xác minh, tạo session đăng nhập
     */
    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam String otp,
            HttpSession session,
            Model model) {

        String email = (String) session.getAttribute("pendingLoginEmail");
        if (email == null)
            return "redirect:/login"; // Session hết hạn

        if (otpService.verifyOtp(email, otp)) {
            // OTP đúng và còn hạn → lấy user từ DB và tạo session
            KhachHang user = service.findByEmail(email);
            session.setAttribute("user", user); // Session đăng nhập
            session.removeAttribute("pendingLoginEmail"); // Xoá session tạm

            return "redirect:/"; // Vào trang chủ
        }

        // OTP sai hoặc hết hạn
        model.addAttribute("error", "❌ Mã OTP không đúng hoặc đã hết hạn (5 phút)!");
        model.addAttribute("email", email);
        model.addAttribute("formAction", "/verify-otp");
        model.addAttribute("pageTitle", "Xác minh đăng nhập");
        return "verify-otp";
    }

    // ================================================================
    // ĐĂNG KÝ
    // ================================================================

    /**
     * BƯỚC 1 (REGISTER): Hiển thị trang đăng ký
     */
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("fbAppId", fbAppId);
        model.addAttribute("googleClientId", googleClientId);
        return "fragments/register"; // → templates/fragments/register.html
    }

    /**
     * BƯỚC 2 (REGISTER): Nhận form đăng ký, kiểm tra trùng email, gửi OTP
     */
    @PostMapping("/register")
    public String register(@ModelAttribute KhachHang kh,
            HttpSession session,
            Model model) {

        // Kiểm tra xem email đã được đăng ký chưa
        if (service.findByEmail(kh.getEmail()) != null) {
            model.addAttribute("error", "❌ Email này đã được đăng ký. Vui lòng dùng email khác.");
            model.addAttribute("fbAppId", fbAppId);
            model.addAttribute("googleClientId", googleClientId);
            return "fragments/register";
        }

        // Email chưa tồn tại → tạo OTP và gửi email xác minh
        String otp = otpService.generateOtp(kh.getEmail());

        // Gửi OTP qua email (nếu chưa cấu hình Gmail → in ra console để test)
        sendOtp(kh.getEmail(), otp);

        // Đặt role mặc định cho user thường
        kh.setRole("USER");
        kh.setTrangthai("ACTIVE");

        // Lưu thông tin user TẠM VÀO SESSION (chưa lưu DB, chờ xác minh OTP xong)
        session.setAttribute("pendingRegisterUser", kh);

        // Chuyển sang trang nhập OTP
        return "redirect:/verify-register-otp";
    }

    /**
     * BƯỚC 3 (REGISTER): Hiển thị trang nhập OTP sau đăng ký
     */
    @GetMapping("/verify-register-otp")
    public String verifyRegisterOtpPage(HttpSession session, Model model) {
        // Lấy thông tin user đang chờ xác minh
        KhachHang kh = (KhachHang) session.getAttribute("pendingRegisterUser");

        // Không có session → quay lại trang đăng ký
        if (kh == null)
            return "redirect:/register";

        model.addAttribute("email", kh.getEmail());
        model.addAttribute("formAction", "/verify-register-otp"); // URL submit OTP
        model.addAttribute("pageTitle", "Xác minh đăng ký tài khoản");
        return "verify-otp"; // Dùng chung template với login OTP
    }

    /**
     * BƯỚC 4 (REGISTER): Nhận OTP, xác minh, lưu user vào DB, đăng nhập luôn
     */
    @PostMapping("/verify-register-otp")
    public String verifyRegisterOtp(@RequestParam String otp,
            HttpSession session,
            Model model) {

        KhachHang kh = (KhachHang) session.getAttribute("pendingRegisterUser");
        if (kh == null)
            return "redirect:/register"; // Session hết hạn

        if (otpService.verifyOtp(kh.getEmail(), otp)) {
            // OTP đúng → đánh dấu đã xác minh email và lưu vào database
            kh.setEmailVerified(true);
            KhachHang saved = service.register(kh); // Lưu vào DB

            // Tạo session đăng nhập luôn sau khi đăng ký thành công
            session.setAttribute("user", saved);
            session.removeAttribute("pendingRegisterUser"); // Xoá session tạm

            return "redirect:/"; // Vào trang chủ
        }

        // OTP sai hoặc hết hạn
        model.addAttribute("error", "❌ Mã OTP không đúng hoặc đã hết hạn (5 phút)!");
        model.addAttribute("email", kh.getEmail());
        model.addAttribute("formAction", "/verify-register-otp");
        model.addAttribute("pageTitle", "Xác minh đăng ký tài khoản");
        return "verify-otp";
    }

    // ================================================================
    // ĐĂNG XUẤT
    // ================================================================

    /**
     * Đăng xuất: xoá toàn bộ session của người dùng
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // Xoá hết dữ liệu session (user, cart, pending...)
        return "redirect:/";
    }
}