package com.example.webdatve.controller;

import com.example.webdatve.model.*;
import com.example.webdatve.repository.*;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.*;
import org.springframework.web.bind.annotation.*;

import java.io.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
public class InvoicePdfController {

    // ================== REPOSITORY ==================
    // Dùng để lấy dữ liệu từ database
    private final HoaDonRepository hoaDonRepository; // bảng hóa đơn
    private final ChiTietHoaDonRepository chiTietHoaDonRepository; // bảng chi tiết ghế
    private final SuatChieuRepository suatChieuRepository; // bảng suất chiếu
    private final PhimRepository phimRepository; // bảng phim

    public InvoicePdfController(HoaDonRepository hoaDonRepository,
                                ChiTietHoaDonRepository chiTietHoaDonRepository,
                                SuatChieuRepository suatChieuRepository,
                                PhimRepository phimRepository) {
        this.hoaDonRepository = hoaDonRepository;
        this.chiTietHoaDonRepository = chiTietHoaDonRepository;
        this.suatChieuRepository = suatChieuRepository;
        this.phimRepository = phimRepository;
    }

    // ================== API TẢI PDF ==================
    @GetMapping({
            "/invoice/pdf/{invoiceId}",
            "/invoice/download/{invoiceId}",
            "/api/pdf/invoice/{invoiceId}.pdf",
            "/file/invoice/{invoiceId}.pdf"
    })
    public void downloadInvoicePdf(@PathVariable int invoiceId, HttpServletResponse response) {
        try {
            // Tạo PDF đầy đủ
            writePdfToResponse(response, invoiceId, generateDetailedPdf(invoiceId));
        } catch (Throwable ex) {
            try {
                // Nếu lỗi → dùng bản fallback đơn giản
                writePdfToResponse(response, invoiceId, generateFallbackPdf(invoiceId));
            } catch (IOException ioException) {
                throw new RuntimeException(ioException);
            }
        }
    }

    // ================== TẠO PDF CHÍNH ==================
    private byte[] generateDetailedPdf(int invoiceId) throws IOException {

        // Lấy hóa đơn từ DB
        Optional<HoaDon> hoaDonOpt = hoaDonRepository.findById(invoiceId);
        if (hoaDonOpt.isEmpty()) {
            return generateFallbackPdf(invoiceId);
        }

        HoaDon hoaDon = hoaDonOpt.get();

        // Lấy danh sách ghế
        List<ChiTietHoaDon> seats = chiTietHoaDonRepository.findByMahd(invoiceId)
                .stream()
                .sorted(Comparator.comparing(ChiTietHoaDon::getMaghe))
                .toList();

        // Lấy suất chiếu
        SuatChieu suatChieu = suatChieuRepository.findById(hoaDon.getMasuat()).orElse(null);

        // Lấy phim
        Phim phim = suatChieu != null ? phimRepository.findById(suatChieu.getMaphim()).orElse(null) : null;

        // Tạo file PDF
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            PDPage page = new PDPage(PDRectangle.A4); // trang A4
            document.addPage(page);

            // Load font (hỗ trợ tiếng Việt)
            FontBundle fonts = fonts(document);

            // Vẽ nội dung vào PDF
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                drawInvoice(content, page, fonts, hoaDon, suatChieu, phim, seats);
            }

            document.save(outputStream);
            return outputStream.toByteArray();
        }
    }

    // ================== VẼ HÓA ĐƠN ==================
    private void drawInvoice(PDPageContentStream content,
                             PDPage page,
                             FontBundle fonts,
                             HoaDon hoaDon,
                             SuatChieu suatChieu,
                             Phim phim,
                             List<ChiTietHoaDon> seats) throws IOException {

        float left = 54f;
        float y = page.getMediaBox().getHeight() - 54f;

        // Format tiền VNĐ
        NumberFormat money = NumberFormat.getInstance(new Locale("vi", "VN"));

        // Lấy dữ liệu hiển thị
        String movieTitle = safe(phim != null ? phim.getTenphim() : "Vé xem phim");
        String customerName = safe(hoaDon.getTenkh());
        String phone = safe(hoaDon.getSdt());
        String email = safe(hoaDon.getEmail());
        String bookingDate = formatBookingDate(hoaDon.getNgaydat());
        String showtime = formatShowtime(suatChieu);
        String room = roomName(suatChieu);
        String seatText = joinSeats(seats);
        String seatCount = String.valueOf(seats == null ? 0 : seats.size());
        String unitText = money.format(pricePerSeat(seats)) + " đ";
        String totalText = money.format(hoaDon.getTongtien() != null ? hoaDon.getTongtien().longValue() : 0L) + " đ";

        // ====== TIÊU ĐỀ ======
        writeText(content, fonts.bold(), 28f, left, y, "HÓA ĐƠN ĐIỆN TỬ");
        y -= 46f;

        // ====== THÔNG TIN ======
        writeText(content, fonts.regular(), 13f, left, y, "Mã hóa đơn: #" + hoaDon.getMahd()); y -= 28f;
        writeText(content, fonts.regular(), 13f, left, y, "Ngày đặt: " + bookingDate); y -= 28f;
        writeText(content, fonts.regular(), 13f, left, y, "Khách hàng: " + customerName); y -= 28f;
        writeText(content, fonts.regular(), 13f, left, y, "Số điện thoại: " + (phone.isBlank() ? "Không có" : phone)); y -= 28f;
        writeText(content, fonts.regular(), 13f, left, y, "Email: " + (email.isBlank() ? "Không có" : email)); y -= 28f;
        writeText(content, fonts.regular(), 13f, left, y, "Tên phim: " + movieTitle); y -= 28f;
        writeText(content, fonts.regular(), 13f, left, y, "Suất chiếu: " + showtime); y -= 28f;
        writeText(content, fonts.regular(), 13f, left, y, "Rạp / Phòng: " + room); y -= 28f;
        writeText(content, fonts.regular(), 13f, left, y, "Ghế: " + seatText); y -= 28f;
        writeText(content, fonts.regular(), 13f, left, y, "Số lượng vé: " + seatCount); y -= 28f;
        writeText(content, fonts.regular(), 13f, left, y, "Đơn giá: " + unitText); y -= 32f;

        // ====== TỔNG TIỀN ======
        writeText(content, fonts.bold(), 15f, left, y, "Tổng tiền: " + totalText);
    }

    // ================== FONT ==================
    private FontBundle fonts(PDDocument document) throws IOException {

        // Load font từ Windows để hiển thị tiếng Việt
        File regularFont = new File("C:\\Windows\\Fonts\\arial.ttf");
        File boldFont = new File("C:\\Windows\\Fonts\\arialbd.ttf");

        if (regularFont.exists() && boldFont.exists()) {
            return new FontBundle(
                    PDType0Font.load(document, regularFont),
                    PDType0Font.load(document, boldFont)
            );
        }

        // Fallback (có thể mất dấu)
        return new FontBundle(
                new PDType1Font(Standard14Fonts.FontName.HELVETICA),
                new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD)
        );
    }

    // ================== VIẾT TEXT ==================
    private void writeText(PDPageContentStream content, PDFont font, float fontSize, float x, float y, String text) throws IOException {
        content.beginText();
        content.setFont(font, fontSize);
        content.newLineAtOffset(x, y);
        content.showText(renderText(text));
        content.endText();
    }

    // ================== FORMAT ==================
    private String formatShowtime(SuatChieu sc) {
        if (sc == null || sc.getThoigianChieu() == null) return "Chưa cập nhật";
        return sc.getThoigianChieu().format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy"));
    }

    private String formatBookingDate(Date date) {
        if (date == null) return "Chưa cập nhật";
        return new SimpleDateFormat("HH:mm dd/MM/yyyy").format(date);
    }

    private String roomName(SuatChieu sc) {
        return sc == null ? "Chưa cập nhật" : "Phòng " + sc.getMaphong();
    }

    private String joinSeats(List<ChiTietHoaDon> seats) {
        if (seats == null || seats.isEmpty()) return "Chưa có";
        return seats.stream().map(ChiTietHoaDon::getMaghe).reduce((a, b) -> a + ", " + b).orElse("");
    }

    private long pricePerSeat(List<ChiTietHoaDon> seats) {
        return (seats == null || seats.isEmpty()) ? 0 : Math.round(seats.get(0).getGiave());
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String renderText(String value) {
        return safe(value).replace('\n', ' ').replace('\r', ' ').replace('\t', ' ');
    }

    // ================== FALLBACK ==================
    private byte[] generateFallbackPdf(int invoiceId) throws IOException {

        Optional<HoaDon> hoaDonOpt = hoaDonRepository.findById(invoiceId);
        HoaDon hoaDon = hoaDonOpt.orElse(null);

        List<ChiTietHoaDon> seats = hoaDon == null ? List.of() : chiTietHoaDonRepository.findByMahd(invoiceId);

        try (PDDocument document = new PDDocument(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            FontBundle fonts = fonts(document);
            NumberFormat money = NumberFormat.getInstance(new Locale("vi", "VN"));

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                writeText(content, fonts.bold(), 22f, 60f, 760f, "HÓA ĐƠN ĐIỆN TỬ");
                writeText(content, fonts.regular(), 12f, 60f, 728f, "Mã hóa đơn: #" + invoiceId);
                writeText(content, fonts.regular(), 12f, 60f, 704f, "Khách hàng: " + safe(hoaDon != null ? hoaDon.getTenkh() : ""));
                writeText(content, fonts.regular(), 12f, 60f, 680f, "Ghế: " + joinSeats(seats));
                writeText(content, fonts.regular(), 12f, 60f, 656f,
                        "Tổng tiền: " + (hoaDon != null ? money.format(hoaDon.getTongtien().longValue()) + " đ" : ""));
            }

            document.save(outputStream);
            return outputStream.toByteArray();
        }
    }

    // ================== TRẢ FILE ==================
    private void writePdfToResponse(HttpServletResponse response, int invoiceId, byte[] pdfBytes) throws IOException {

        // Thiết lập header để trình duyệt tải file
        response.reset();
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"hoa-don-" + invoiceId + ".pdf\"");
        response.setContentLength(pdfBytes.length);

        try (OutputStream os = response.getOutputStream()) {
            os.write(pdfBytes);
            os.flush();
        }
    }

    // Class chứa font
    private record FontBundle(PDFont regular, PDFont bold) {}
}