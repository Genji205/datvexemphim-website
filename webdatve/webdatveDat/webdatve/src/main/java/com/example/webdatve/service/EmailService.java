package com.example.webdatve.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * EmailService - Gửi email OTP qua Gmail SMTP
 *
 * Spring tự động inject JavaMailSender dựa trên cấu hình
 * trong application.properties (spring.mail.*)
 *
 * Sử dụng MimeMessage để gửi email HTML (có định dạng đẹp)
 */
@Service
public class EmailService {

    // JavaMailSender được Spring tạo sẵn từ cấu hình application.properties
    @Autowired
    private JavaMailSender mailSender;

    /**
     * Gửi mã OTP đến email người dùng
     *
     * @param toEmail Địa chỉ email nhận (email của user)
     * @param otp     Mã OTP 6 số cần gửi
     * @throws MessagingException Nếu gửi email thất bại (sai config, mất mạng...)
     */
    public void sendOtpEmail(String toEmail, String otp) throws MessagingException {
        // Tạo MimeMessage (hỗ trợ HTML, UTF-8, attachment...)
        MimeMessage message = mailSender.createMimeMessage();

        // MimeMessageHelper giúp set các trường email dễ hơn
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setTo(toEmail);
        helper.setSubject("🎬 Mã xác minh OTP - Rạp Phim Online");

        // Nội dung email dạng HTML - giao diện đẹp phong cách rạp chiếu phim
        String htmlContent = """
                <div style="font-family: 'Segoe UI', Arial, sans-serif; max-width: 520px; margin: auto;
                            background: #0d0d1a; color: white; border-radius: 16px; overflow: hidden;
                            border: 1px solid #e50914;">
                    <!-- Header -->
                    <div style="background: linear-gradient(135deg, #e50914, #8b0000);
                                padding: 28px; text-align: center;">
                        <h1 style="margin: 0; font-size: 22px; letter-spacing: 2px;">🎬 RẠP PHIM ONLINE</h1>
                        <p style="margin: 6px 0 0; color: #ffcccc; font-size: 13px;">Xác minh tài khoản</p>
                    </div>

                    <!-- Body -->
                    <div style="padding: 36px 32px; text-align: center;">
                        <h2 style="color: #e50914; margin: 0 0 8px;">Mã xác minh của bạn</h2>
                        <p style="color: #aaa; margin: 0 0 24px; font-size: 14px;">
                            Nhập mã bên dưới để xác minh tài khoản. Mã chỉ có hiệu lực trong <strong style="color:white">5 phút</strong>.
                        </p>

                        <!-- OTP Box -->
                        <div style="background: #1a1a2e; border: 2px solid #e50914; border-radius: 12px;
                                    padding: 24px; margin: 0 auto 24px; display: inline-block;
                                    letter-spacing: 12px; font-size: 40px; font-weight: bold; color: #e50914;
                                    min-width: 260px;">
                            %s
                        </div>

                        <p style="color: #666; font-size: 12px; margin: 0;">
                            Nếu bạn không yêu cầu mã này, hãy bỏ qua email này.
                        </p>
                    </div>

                    <!-- Footer -->
                    <div style="background: #1a1a2e; padding: 16px; text-align: center;">
                        <p style="color: #555; font-size: 11px; margin: 0;">
                            © 2025 Rạp Phim Online · Không trả lời email này
                        </p>
                    </div>
                </div>
                """.formatted(otp);

        // Tham số thứ 2 = true: nội dung là HTML (không phải plain text)
        helper.setText(htmlContent, true);

        // Gửi email
        mailSender.send(message);
    }
}
