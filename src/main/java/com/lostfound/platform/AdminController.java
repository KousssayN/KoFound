package com.lostfound.platform;

import com.lostfound.platform.entity.*;
import com.lostfound.platform.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Helper to check if user is ADMIN or STAFF
    private boolean isAdminOrStaff(Authentication auth) {
        if (auth == null || !auth.isAuthenticated())
            return false;
        User user = userRepository.findByEmail(auth.getName());
        if (user == null || user.getRole() == null)
            return false;
        String role = user.getRole().getName();
        return role.equals("ADMIN") || role.equals("STAFF");
    }

    @GetMapping("/pending-reports")
    public String pendingReports(Model model, Authentication auth,
            @RequestParam(defaultValue = "0") int page) {
        if (!isAdminOrStaff(auth))
            return "redirect:/";
        Pageable pageable = PageRequest.of(page, 3);
        Page<Report> reportPage = reportRepository.findByStatus(ReportStatus.PENDING, pageable);
        model.addAttribute("reports", reportPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", reportPage.getTotalPages());
        return "pending-reports";
    }

    @PostMapping("/approve/{id}")
    public String approveReport(@PathVariable Long id, Authentication auth) {
        if (!isAdminOrStaff(auth))
            return "redirect:/";
        Report report = reportRepository.findById(id).orElse(null);
        if (report != null && report.getStatus() == ReportStatus.PENDING) {
            report.setStatus(ReportStatus.ACTIVE);
            reportRepository.save(report);
        }
        return "redirect:/admin/pending-reports";
    }

    @PostMapping("/reject/{id}")
    public String rejectReport(@PathVariable Long id, Authentication auth) {
        if (!isAdminOrStaff(auth))
            return "redirect:/";
        Report report = reportRepository.findById(id).orElse(null);
        if (report != null && report.getStatus() == ReportStatus.PENDING) {
            reportRepository.delete(report);
        }
        return "redirect:/admin/pending-reports";
    }

    @GetMapping("/create-user")
    public String showCreateUserForm(Model model, Authentication auth) {
        if (!isAdminOrStaff(auth))
            return "redirect:/";
        model.addAttribute("roles", roleRepository.findAll());
        return "create-user";
    }

    @PostMapping("/create-user")
    public String createUser(@RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String phoneNumber,
            @RequestParam Long roleId,
            Authentication auth) {
        if (!isAdminOrStaff(auth))
            return "redirect:/";

        if (userRepository.findByEmail(email) != null) {
            return "redirect:/admin/create-user?error=email exists";
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setPublicId("USR-" + System.currentTimeMillis());
        user.setPhoneNumber(phoneNumber);
        user.setCreatedAt(LocalDateTime.now());
        user.setRole(roleRepository.findById(roleId).orElse(null));
        userRepository.save(user);

        return "redirect:/admin/create-user?success";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth) {
        if (!isAdminOrStaff(auth))
            return "redirect:/";

        // --- User counts ---
        long totalUsers = userRepository.count();
        long studentCount = userRepository.countByRoleName("STUDENT");
        long staffCount = userRepository.countByRoleName("STAFF");
        long adminCount = userRepository.countByRoleName("ADMIN");

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("studentCount", studentCount);
        model.addAttribute("staffCount", staffCount);
        model.addAttribute("adminCount", adminCount);

        // --- Report stats ---
        long totalLostEver = reportRepository.countByType(ReportType.LOST);
        long recoveredLost = reportRepository.countByTypeAndStatus(ReportType.LOST, ReportStatus.RECOVERED);
        long activeLost = reportRepository.countByTypeAndStatus(ReportType.LOST, ReportStatus.ACTIVE);
        long activeFound = reportRepository.countByTypeAndStatus(ReportType.FOUND, ReportStatus.ACTIVE);
        long expiredLost = reportRepository.countByTypeAndStatus(ReportType.LOST, ReportStatus.EXPIRED);
        long expiredFound = reportRepository.countByTypeAndStatus(ReportType.FOUND, ReportStatus.EXPIRED);
        double recoveryRate = totalLostEver > 0 ? (recoveredLost * 100.0 / totalLostEver) : 0;

        model.addAttribute("totalLostEver", totalLostEver);
        model.addAttribute("activeLost", activeLost);
        model.addAttribute("activeFound", activeFound);
        model.addAttribute("recoveredLost", recoveredLost);
        model.addAttribute("expiredLost", expiredLost);
        model.addAttribute("expiredFound", expiredFound);
        model.addAttribute("recoveryRate", Math.round(recoveryRate * 100) / 100.0);

        // --- Category and location data (as before) ---
        List<Object[]> categoryData = reportRepository.countByCategory();
        List<String> categoryLabels = new ArrayList<>();
        List<Long> categoryCounts = new ArrayList<>();
        for (Object[] row : categoryData) {
            categoryLabels.add((String) row[0]);
            categoryCounts.add((Long) row[1]);
        }
        model.addAttribute("categoryLabels", categoryLabels);
        model.addAttribute("categoryCounts", categoryCounts);

        List<Object[]> locationData = reportRepository.countByLocation();
        List<String> locationLabels = new ArrayList<>();
        List<Long> locationCounts = new ArrayList<>();
        for (int i = 0; i < Math.min(5, locationData.size()); i++) {
            locationLabels.add((String) locationData.get(i)[0]);
            locationCounts.add((Long) locationData.get(i)[1]);
        }
        model.addAttribute("locationLabels", locationLabels);
        model.addAttribute("locationCounts", locationCounts);

        // --- Weekly and monthly report counts ---
        List<Object[]> weeklyData = reportRepository.countReportsPerDayLastWeek();
        List<String> weekLabels = new ArrayList<>();
        List<Long> weekCounts = new ArrayList<>();
        for (Object[] row : weeklyData) {
            weekLabels.add(row[0].toString()); // date as string
            weekCounts.add((Long) row[1]);
        }
        model.addAttribute("weekLabels", weekLabels);
        model.addAttribute("weekCounts", weekCounts);

        List<Object[]> monthlyData = reportRepository.countReportsPerMonthLast6Months();
        List<String> monthLabels = new ArrayList<>();
        List<Long> monthCounts = new ArrayList<>();
        for (Object[] row : monthlyData) {
            // Format month as "MMM YYYY"
            java.sql.Timestamp ts = (java.sql.Timestamp) row[0];
            String monthName = new java.text.SimpleDateFormat("MMM yyyy").format(ts);
            monthLabels.add(monthName);
            monthCounts.add((Long) row[1]);
        }
        model.addAttribute("monthLabels", monthLabels);
        model.addAttribute("monthCounts", monthCounts);

        return "admin-dashboard";
    }
}
