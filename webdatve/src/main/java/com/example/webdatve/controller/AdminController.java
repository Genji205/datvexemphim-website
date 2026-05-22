package com.example.webdatve.controller;

import com.example.webdatve.model.KhachHang;
import com.example.webdatve.repository.HoaDonRepository;
import com.example.webdatve.repository.KhachHangRepository;
import com.example.webdatve.repository.PhimRepository;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

// @Controller: đánh dấu class này là controller của Spring MVC
@Controller
public class AdminController {

    // @Autowired: Spring sẽ tự động tiêm bean tương ứng từ context
    @Autowired
    private HoaDonRepository hoaDonRepo;

    @Autowired
    private KhachHangRepository userRepo; // ✅ FIX

    @Autowired
    private PhimRepository phimRepo; // ✅ FIX

    // @GetMapping("/admin"): xử lý GET request tới đường dẫn /admin
    @GetMapping("/admin")
    public String adminPage(HttpSession session,
                            Model model,
                            // @RequestParam: đọc tham số từ query string URL
                            @RequestParam(required = false) String fromDate,
                            @RequestParam(required = false) String toDate,
                            @RequestParam(required = false) String clear){

        // Lấy thông tin user từ session
        KhachHang user = (KhachHang) session.getAttribute("user");

        // Nếu không phải admin hoặc chưa đăng nhập, trả về trang chủ
        if(user == null || !"ADMIN".equals(user.getRole())){
            return "redirect:/";
        }

        // Lưu thông tin user và các tổng quan cơ bản
        model.addAttribute("user", user);
        // totalMovies: tổng số phim hiện có trong hệ thống
        model.addAttribute("totalMovies", phimRepo.count());
        // totalUsers: tổng số khách hàng / người dùng đang có
        model.addAttribute("totalUsers", userRepo.count());

        // Kiểm tra filter ngày được gửi lên từ dashboard
        boolean filterActive = fromDate != null && !fromDate.isEmpty();
        String startDate = filterActive ? fromDate : null;
        String endDate = filterActive ? (toDate != null && !toDate.isEmpty() ? toDate : fromDate) : null;

        // Nếu nhấn Xóa, xoá filter trong session và dùng mặc định
        if(clear != null){
            session.removeAttribute("adminFilterFromDate");
            session.removeAttribute("adminFilterToDate");
            filterActive = false;
            startDate = null;
            endDate = null;
        } else if(!filterActive){
            // Nếu không có filter mới, dùng filter lưu trong session nếu có
            String storedFrom = (String) session.getAttribute("adminFilterFromDate");
            String storedTo = (String) session.getAttribute("adminFilterToDate");
            if(storedFrom != null && storedTo != null){
                filterActive = true;
                startDate = storedFrom;
                endDate = storedTo;
            }
        }

        String chartStart;
        String chartEnd;
        Double currentRevenue;
        long dayCount;

        if(filterActive && endDate != null){
            // Lưu filter vào session để giữ khi điều hướng sang trang khác
            session.setAttribute("adminFilterFromDate", startDate);
            session.setAttribute("adminFilterToDate", endDate);

            // Lấy dữ liệu báo cáo theo khoảng lọc
            Long filteredTickets = hoaDonRepo.countBillsBetweenDates(startDate, endDate);
            Double filteredRevenue = hoaDonRepo.getRevenueBetweenDates(startDate, endDate);
            List<Object[]> filteredBills = hoaDonRepo.getBillsBetweenDates(startDate, endDate);
            Long successOrders = hoaDonRepo.countSuccessBillsBetweenDates(startDate, endDate);
            Long pendingOrders = hoaDonRepo.countPendingBillsBetweenDates(startDate, endDate);
            Long distinctCustomers = hoaDonRepo.countDistinctCustomersBetweenDates(startDate, endDate);
            dayCount = ChronoUnit.DAYS.between(LocalDate.parse(startDate), LocalDate.parse(endDate)) + 1;

            // Đổ dữ liệu vào view cho dashboard theo khoảng lọc
            // totalTickets: số đơn / hóa đơn trong khoảng ngày đã chọn
            model.addAttribute("totalTickets", filteredTickets == null ? 0 : filteredTickets);
            // totalRevenue: tổng doanh thu từ đơn thành công/đã thanh toán trong khoảng ngày
            model.addAttribute("totalRevenue", filteredRevenue == null ? 0 : filteredRevenue);
            // dashboardBills: danh sách chi tiết hóa đơn để hiển thị bảng chi tiết
            model.addAttribute("dashboardBills", filteredBills);
            // successfulOrders: số đơn đã thanh toán thành công
            model.addAttribute("successfulOrders", successOrders == null ? 0 : successOrders);
            // pendingOrders: số đơn đang chờ xử lý hoặc chưa thanh toán
            model.addAttribute("pendingOrders", pendingOrders == null ? 0 : pendingOrders);
            // newCustomers: số khách hàng mới / khác hàng khác nhau trong khoảng
            model.addAttribute("newCustomers", distinctCustomers == null ? 0 : distinctCustomers);
            model.addAttribute("filterActive", true);
            currentRevenue = filteredRevenue == null ? 0 : filteredRevenue;

            chartStart = startDate;
            chartEnd = endDate;
        } else {
            // Dùng mặc định 7 ngày gần nhất nếu không có filter
            String defaultStart = LocalDate.now().minusDays(6).toString();
            String defaultEnd = LocalDate.now().toString();
            Double weekRevenue = hoaDonRepo.getRevenueBetweenDates(defaultStart, defaultEnd);
            Long successOrders = hoaDonRepo.countSuccessBillsBetweenDates(defaultStart, defaultEnd);
            Long pendingOrders = hoaDonRepo.countPendingBillsBetweenDates(defaultStart, defaultEnd);
            Long distinctCustomers = hoaDonRepo.countDistinctCustomersBetweenDates(defaultStart, defaultEnd);
            Long filteredTickets = hoaDonRepo.countBillsBetweenDates(defaultStart, defaultEnd);
            List<Object[]> filteredBills = hoaDonRepo.getBillsBetweenDates(defaultStart, defaultEnd);
            dayCount = ChronoUnit.DAYS.between(LocalDate.parse(defaultStart), LocalDate.parse(defaultEnd)) + 1;

            // Đổ dữ liệu mặc định 7 ngày gần nhất nếu chưa filter
            model.addAttribute("totalTickets", filteredTickets == null ? 0 : filteredTickets);
            model.addAttribute("totalRevenue", weekRevenue == null ? 0 : weekRevenue);
            model.addAttribute("dashboardBills", filteredBills);
            model.addAttribute("successfulOrders", successOrders == null ? 0 : successOrders);
            model.addAttribute("pendingOrders", pendingOrders == null ? 0 : pendingOrders);
            model.addAttribute("newCustomers", distinctCustomers == null ? 0 : distinctCustomers);
            model.addAttribute("filterActive", false);
            currentRevenue = weekRevenue == null ? 0 : weekRevenue;

            chartStart = defaultStart;
            chartEnd = defaultEnd;
        }

        // Chuẩn bị dữ liệu biểu đồ và trung bình doanh thu trên toàn bộ khoảng lọc
        List<Object[]> chartData = hoaDonRepo.getRevenuePerDayBetweenDates(chartStart, chartEnd);
        model.addAttribute("averageRevenuePerDay", dayCount > 0 ? Math.round(currentRevenue / dayCount) : 0);
        
        double maxRevenue = chartData.stream()
                .mapToDouble(point -> point[1] == null ? 0 : ((Number) point[1]).doubleValue())
                .max().orElse(1);
        List<Integer> chartHeights = chartData.stream()
                .map(point -> {
                    Number revenue = point[1] == null ? 0 : (Number) point[1];
                    return (int) Math.max(8, Math.round((revenue.doubleValue() / maxRevenue) * 100));
                })
                .collect(Collectors.toList());

        model.addAttribute("chartData", chartData);
        model.addAttribute("chartMaxRevenue", maxRevenue);
        model.addAttribute("chartHeights", chartHeights);
        model.addAttribute("selectedFromDate", startDate);
        model.addAttribute("selectedToDate", endDate);

        return "admin/dashboard";
    }

    // @GetMapping("/admin/export"): xử lý GET request xuất báo cáo từ dashboard
    @GetMapping("/admin/export")
    public void exportDashboardReport(HttpSession session,
                                      HttpServletResponse response,
                                      @RequestParam(required = false) String fromDate,
                                      @RequestParam(required = false) String toDate) throws IOException {
        KhachHang user = (KhachHang) session.getAttribute("user");
        if(user == null || !"ADMIN".equals(user.getRole())){
            response.sendRedirect("/");
            return;
        }

        boolean filterActive = fromDate != null && !fromDate.isEmpty();
        String startDate = filterActive ? fromDate : LocalDate.now().minusDays(6).toString();
        String endDate = filterActive ? (toDate != null && !toDate.isEmpty() ? toDate : fromDate) : LocalDate.now().toString();

        Long totalOrders = hoaDonRepo.countBillsBetweenDates(startDate, endDate);
        Double totalRevenue = hoaDonRepo.getRevenueBetweenDates(startDate, endDate);
        Long distinctCustomers = hoaDonRepo.countDistinctCustomersBetweenDates(startDate, endDate);
        Long successOrders = hoaDonRepo.countSuccessBillsBetweenDates(startDate, endDate);
        Long pendingOrders = hoaDonRepo.countPendingBillsBetweenDates(startDate, endDate);
        List<Object[]> dailyRevenue = hoaDonRepo.getRevenuePerDayBetweenDates(startDate, endDate);

        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=report-dashboard.csv");

        try (PrintWriter writer = response.getWriter()) {
            writer.write('\uFEFF');
            writer.println("Report type,Dashboard report");
            writer.println("Report period," + startDate + " → " + endDate);
            writer.println();
            writer.println("Metric,Value");
            writer.println("Total orders," + (totalOrders == null ? 0 : totalOrders));
            writer.println("Total revenue," + formatCurrency(totalRevenue));
            writer.println("Distinct customers," + (distinctCustomers == null ? 0 : distinctCustomers));
            writer.println("Successful orders," + (successOrders == null ? 0 : successOrders));
            writer.println("Pending orders," + (pendingOrders == null ? 0 : pendingOrders));
            writer.println();
            writer.println("Daily revenue,");
            writer.println("Date,Revenue");
            DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            for (Object[] point : dailyRevenue) {
                String day = "";
                if (point[0] != null) {
                    Object dateObj = point[0];
                    if (dateObj instanceof java.time.LocalDate) {
                        day = dayFormatter.format((java.time.LocalDate) dateObj);
                    } else if (dateObj instanceof java.sql.Date) {
                        day = dayFormatter.format(((java.sql.Date) dateObj).toLocalDate());
                    } else if (dateObj instanceof java.util.Date) {
                        day = dayFormatter.format(((java.util.Date) dateObj).toInstant()
                                .atZone(java.time.ZoneId.systemDefault()).toLocalDate());
                    } else {
                        day = dateObj.toString();
                    }
                }
                String revenue = point[1] == null ? formatCurrency(0.0) : formatCurrency(((Number) point[1]).doubleValue());
                writer.printf("%s,%s%n", escapeCsv(day), escapeCsv(revenue));
            }
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\n") || value.contains("\r") || value.contains("\"") ) {
            value = value.replace("\"", "\"\"");
            return '"' + value + '"';
        }
        return value;
    }

    private String formatCurrency(Double amount) {
        if (amount == null) {
            amount = 0.0;
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("vi", "VN"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat formatter = new DecimalFormat("#,##0", symbols);
        return formatter.format(amount) + " đ";
    }
}