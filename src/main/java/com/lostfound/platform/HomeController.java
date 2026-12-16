package com.lostfound.platform;

import java.util.List;
import java.util.Random;

import com.lostfound.platform.entity.Match;
import com.lostfound.platform.entity.Category;
import com.lostfound.platform.entity.User;
import com.lostfound.platform.repository.UserRepository;

import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import com.lostfound.platform.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import com.lostfound.platform.entity.Report;
import com.lostfound.platform.entity.ReportType;
import com.lostfound.platform.entity.ReportStatus;
import com.lostfound.platform.repository.CategoryRepository;
import com.lostfound.platform.repository.ReportRepository;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.StringUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.Random;
import com.lostfound.platform.entity.MatchStatus;
import com.lostfound.platform.entity.ReportStatus;
import com.lostfound.platform.repository.MatchRepository; 
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isLoggedIn = auth != null && auth.isAuthenticated()
                && !(auth.getPrincipal() instanceof String && auth.getPrincipal().equals("anonymousUser"));
        model.addAttribute("isLoggedIn", isLoggedIn);
        if (isLoggedIn) {
            String email = auth.getName();
            User user = userRepository.findByEmail(email);
            model.addAttribute("username", email);
            // Check if user has ADMIN role
            boolean isAdmin = user != null && user.getRole() != null && "ADMIN".equals(user.getRole().getName());
            model.addAttribute("isAdmin", isAdmin);
        }
        return "index";
    }

    @GetMapping("/register")
    public String showRegisterForm() {
        return "register";
    }

    @Autowired
    private EmailService emailService;
    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public String registerUser(@RequestParam String name,
            @RequestParam String email,
            @RequestParam String phoneNumber,
            @RequestParam String password,
            @RequestParam Boolean termsAccepted,
            HttpSession session) {
        if (!termsAccepted) {
            return "redirect:/register?error=must accept terms";
        }
        // Check if email already exists
        if (userRepository.findByEmail(email) != null) {
            return "redirect:/register?error=email exists";
        }

        // Generate 6-digit code
        String code = String.format("%06d", new Random().nextInt(999999));

        // Store registration data and code in session
        session.setAttribute("reg_name", name);
        session.setAttribute("reg_email", email);
        session.setAttribute("reg_phone", phoneNumber);
        session.setAttribute("reg_password", passwordEncoder.encode(password));
        session.setAttribute("reg_code", code);
        session.setAttribute("reg_code_time", System.currentTimeMillis());

        // Send email with code
        try {
            emailService.sendVerificationCode(email, code);
        } catch (Exception e) {
            System.out.println("Failed to send verification email: " + e.getMessage());
            return "redirect:/register?error=email failed";
        }

        return "redirect:/verify";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @GetMapping("/report/form")
    public String showReportForm(Model model) {
        List<Category> categories = categoryRepository.findAll();
        model.addAttribute("categories", categories);
        return "report-form";
    }

    @PostMapping("/report/submit")
    public String submitReport(@RequestParam String type,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam Long categoryId,
            @RequestParam String location,
            @RequestParam String date,
            @RequestParam(required = false) MultipartFile photo,
            @RequestParam(required = false) String storageLocation) {

        // Get authenticated user from security context
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            return "redirect:/login";
        }

        String email = auth.getName();
        User user = userRepository.findByEmail(email);
        if (user == null) {
            return "redirect:/login";
        }

        // Create new report
        Report report = new Report();
        report.setUser(user);
        report.setType(ReportType.valueOf(type));
        report.setTitle(title);
        report.setDescription(description);
        Category category = categoryRepository.findById(categoryId).orElse(null);
        report.setLocation(location);
        report.setDate(LocalDate.parse(date));
        report.setStatus(ReportStatus.ACTIVE);
        report.setCreatedAt(LocalDateTime.now());
        report.setCategory(category);
        // Handle photo upload
        if (photo != null && !photo.isEmpty()) {
            try {
                Path uploadDir = Paths.get("uploads").toAbsolutePath().normalize();
                Files.createDirectories(uploadDir);
                String originalFilename = StringUtils.cleanPath(photo.getOriginalFilename());
                String fileName = UUID.randomUUID().toString() + "_" + originalFilename;
                Path targetPath = uploadDir.resolve(fileName);
                photo.transferTo(targetPath.toFile());
                // Store relative path instead of absolute path
                report.setPhotoPath("uploads/" + fileName);
                System.out.println("Photo saved to: " + targetPath);
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("Photo upload failed: " + e.getMessage());
            }
        } else {
            System.out.println("No photo uploaded.");
        }

        // For found items, set storage location
        if (type.equals("FOUND") && storageLocation != null && !storageLocation.isEmpty()) {
            report.setStorageLocation(storageLocation);
        }

        // Set expiry
        LocalDate expiryDate = type.equals("FOUND") ? LocalDate.now().plusDays(30) : LocalDate.now().plusDays(60);
        report.setExpiresAt(expiryDate);

        reportRepository.save(report);
        System.out.println("Report saved with ID: " + report.getId() + ", photoPath: " + report.getPhotoPath());
        try {
            matchingService.findMatchesForReport(report);
        } catch (Exception e) {
            System.out.println("ERROR in matching engine: " + e.getMessage());
            e.printStackTrace();
        }
        return "redirect:/my-reports";
    }

   @GetMapping("/my-reports")
   public String myReports(Model model, Authentication auth,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(required = false) String filterType,
                           @RequestParam(required = false) String filterDateFrom,
                           @RequestParam(required = false) String filterDateTo,
                           @RequestParam(required = false) String filterId) {
       String email = auth.getName();
       User user = userRepository.findByEmail(email);
       Pageable pageable = PageRequest.of(page, 3);
       
       // Validate filterType if provided
       String type = null;
       if (filterType != null && !filterType.isEmpty()) {
           try {
               ReportType.valueOf(filterType);
               type = filterType;
           } catch (IllegalArgumentException e) {
               type = null;
           }
       }
       
       LocalDate dateFrom = null;
       if (filterDateFrom != null && !filterDateFrom.isEmpty()) {
           try {
               dateFrom = LocalDate.parse(filterDateFrom);
           } catch (Exception e) {
               dateFrom = null;
           }
       }
       
       LocalDate dateTo = null;
       if (filterDateTo != null && !filterDateTo.isEmpty()) {
           try {
               dateTo = LocalDate.parse(filterDateTo);
           } catch (Exception e) {
               dateTo = null;
           }
       }
       
       String idLike = null;
       if (filterId != null && !filterId.trim().isEmpty()) {
           idLike = filterId.trim();
       }
       
       Page<Report> reportPage = reportRepository.findFilteredByUserId(
           user.getId(), type, dateFrom, dateTo, idLike, pageable);
       
       model.addAttribute("reports", reportPage.getContent());
       model.addAttribute("currentPage", page);
       model.addAttribute("totalPages", reportPage.getTotalPages());
       model.addAttribute("currentUser", user);  // Add currentUser for template
       
       // Pass current filters back for form
       model.addAttribute("filterType", filterType);
       model.addAttribute("filterDateFrom", filterDateFrom);
       model.addAttribute("filterDateTo", filterDateTo);
       model.addAttribute("filterId", filterId);
       
       return "my-reports";
   }



    @GetMapping("/admin/add-category")
    public String showAddCategoryForm(Authentication auth, Model model) {
        // Check if user is admin
        if (!isAdmin(auth)) {
            return "redirect:/";
        }
        return "add-category";
    }

    @PostMapping("/admin/add-category")
    public String addCategory(@RequestParam String categoryName, Authentication auth) {
        if (!isAdmin(auth)) {
            return "redirect:/";
        }
        if (categoryName != null && !categoryName.trim().isEmpty()) {
            Category newCategory = new Category();
            newCategory.setName(categoryName.trim());
            categoryRepository.save(newCategory);
        }
        return "redirect:/admin/add-category?success";
    }

    // Helper method to check admin role
    private boolean isAdmin(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            return false;
        }
        String email = auth.getName();
        User user = userRepository.findByEmail(email);
        return user != null && user.getRole() != null && "ADMIN".equals(user.getRole().getName());
    }

    @Autowired
    private MatchingService matchingService;

    @Autowired
    private MatchRepository matchRepository;

   @GetMapping("/my-matches")
public String myMatches(Model model, Authentication auth,
                        @RequestParam(defaultValue = "0") int page) {
    String email = auth.getName();
    User user = userRepository.findByEmail(email);
    Pageable pageable = PageRequest.of(page, 3);
    Page<Match> matchPage = matchRepository.findByLostReportUserOrFoundReportUser(user, user, pageable);
    model.addAttribute("matches", matchPage.getContent());
    model.addAttribute("currentUser", user);
    model.addAttribute("currentPage", page);
    model.addAttribute("totalPages", matchPage.getTotalPages());
    return "my-matches";
}

    @GetMapping("/confirm-match/{id}")
    public String confirmMatch(@PathVariable Long id, Authentication auth) {
        Match match = matchRepository.findById(id).orElse(null);
        if (match != null && auth.getName().equals(match.getLostReport().getUser().getEmail())) {
            if (match.getStatus() == MatchStatus.PENDING) {
                match.setStatus(MatchStatus.CONFIRMED);
                matchRepository.save(match);
            }
        }
        return "redirect:/my-matches";
    }

@GetMapping("/mark-recovered/{id}")
    public String markRecovered(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        Match match = matchRepository.findById(id).orElse(null);
        if (match == null) {
            redirectAttributes.addFlashAttribute("error", "Match not found.");
            return "redirect:/my-matches";
        }
        if (!auth.getName().equals(match.getLostReport().getUser().getEmail())) {
            redirectAttributes.addFlashAttribute("error", "Only the lost item owner can mark as recovered.");
            return "redirect:/my-matches";
        }
        if (match.getStatus() != MatchStatus.CONFIRMED) {
            redirectAttributes.addFlashAttribute("error", "Match must be confirmed first.");
            return "redirect:/my-matches";
        }
        // Mark both reports as RECOVERED
        Report lostReport = match.getLostReport();
        Report foundReport = match.getFoundReport();
        lostReport.setStatus(ReportStatus.RECOVERED);
        foundReport.setStatus(ReportStatus.RECOVERED);
        reportRepository.save(lostReport);
        reportRepository.save(foundReport);

        // Mark this match as RECOVERED
        match.setStatus(MatchStatus.RECOVERED);
        matchRepository.save(match);

        // Reject all other pending matches for this lost report
        matchRepository.rejectOtherPendingMatches(lostReport);
        redirectAttributes.addFlashAttribute("success", "Item recovered successfully! ✓");
        return "redirect:/my-matches";
    }

    @GetMapping("/reject-match/{id}")
    public String rejectMatch(@PathVariable Long id, Authentication auth) {
        Match match = matchRepository.findById(id).orElse(null);
        if (match != null && auth.getName().equals(match.getLostReport().getUser().getEmail())) {
            // Delete the match entirely
            matchRepository.delete(match);
            System.out.println("Match " + id + " rejected and deleted.");
        }
        return "redirect:/my-matches";
    }

    @GetMapping("/delete-report/{id}")
    public String deleteReport(@PathVariable Long id, Authentication auth) {
        Report report = reportRepository.findById(id).orElse(null);
        if (report != null && auth.getName().equals(report.getUser().getEmail())) {
            // Only allow deletion if status is PENDING or ACTIVE (not RECOVERED or EXPIRED)
            if (report.getStatus() == ReportStatus.PENDING || report.getStatus() == ReportStatus.ACTIVE) {
                // Delete any matches related to this report first
                List<Match> matches = matchRepository.findAllByReport(report);
                matchRepository.deleteAll(matches);
                reportRepository.delete(report);
                System.out.println("Report " + id + " deleted by user.");
            }
        }
        return "redirect:/my-reports";
    }

    // Show profile page
    @GetMapping("/profile")
    public String showProfile(Model model, Authentication auth) {
        String email = auth.getName();
        User user = userRepository.findByEmail(email);
        model.addAttribute("user", user);
        return "profile";
    }

    // Update profile
    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String name,
            @RequestParam String phoneNumber,
            @RequestParam(required = false) String currentPassword,
            @RequestParam(required = false) String newPassword,
            Authentication auth) {
        String email = auth.getName();
        User user = userRepository.findByEmail(email);

        // Update name and phone
        user.setName(name);
        user.setPhoneNumber(phoneNumber);

        // Update password if provided
        if (currentPassword != null && !currentPassword.isEmpty() &&
                newPassword != null && !newPassword.isEmpty()) {
            if (passwordEncoder.matches(currentPassword, user.getPassword())) {
                user.setPassword(passwordEncoder.encode(newPassword));
            } else {
                return "redirect:/profile?error=wrong password";
            }
        }

        userRepository.save(user);
        return "redirect:/profile?success";
    }

    // Show edit form
    @GetMapping("/edit-report/{id}")
    public String showEditForm(@PathVariable Long id, Model model, Authentication auth) {
        Report report = reportRepository.findById(id).orElse(null);
        if (report == null || !auth.getName().equals(report.getUser().getEmail())) {
            return "redirect:/my-reports";
        }
        // Only allow editing if not recovered or expired
        if (report.getStatus() == ReportStatus.RECOVERED || report.getStatus() == ReportStatus.EXPIRED) {
            return "redirect:/my-reports";
        }
        model.addAttribute("report", report);
        model.addAttribute("categories", categoryRepository.findAll());
        return "edit-report";
    }

    // Process edit form submission
    @PostMapping("/edit-report/{id}")
    public String updateReport(@PathVariable Long id,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam Long categoryId,
            @RequestParam String location,
            @RequestParam String date,
            @RequestParam(required = false) MultipartFile photo,
            Authentication auth) {
        Report report = reportRepository.findById(id).orElse(null);
        if (report == null || !auth.getName().equals(report.getUser().getEmail())) {
            return "redirect:/my-reports";
        }
        if (report.getStatus() == ReportStatus.RECOVERED || report.getStatus() == ReportStatus.EXPIRED) {
            return "redirect:/my-reports";
        }

        // Update fields
        report.setTitle(title);
        report.setDescription(description);
        Category category = categoryRepository.findById(categoryId).orElse(null);
        report.setCategory(category);
        report.setLocation(location);
        report.setDate(LocalDate.parse(date));
        
        // Handle photo upload
        if (photo != null && !photo.isEmpty()) {
            try {
                Path uploadDir = Paths.get("uploads").toAbsolutePath().normalize();
                Files.createDirectories(uploadDir);
                String originalFilename = StringUtils.cleanPath(photo.getOriginalFilename());
                String fileName = UUID.randomUUID().toString() + "_" + originalFilename;
                Path targetPath = uploadDir.resolve(fileName);
                photo.transferTo(targetPath.toFile());
                // Store relative path instead of absolute path
                report.setPhotoPath("uploads/" + fileName);
                System.out.println("Photo updated to: " + targetPath);
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("Photo upload failed: " + e.getMessage());
            }
        }
        
        reportRepository.save(report);

        // Re-run matching engine (optional, to find new matches after edit)
        matchingService.findMatchesForReport(report);

        return "redirect:/my-reports?edited";
    }
    @GetMapping("/verify")
public String showVerifyPage() {
    return "verify";
}

@PostMapping("/verify")
public String verifyCode(@RequestParam String code, HttpSession session) {
    String storedCode = (String) session.getAttribute("reg_code");
    Long codeTime = (Long) session.getAttribute("reg_code_time");
    
    if (storedCode == null || codeTime == null) {
        return "redirect:/register";
    }
    
    // Check expiry (10 minutes = 600000 ms)
    if (System.currentTimeMillis() - codeTime > 600000) {
        session.removeAttribute("reg_code");
        return "redirect:/verify?error=expired";
    }
    
    if (!storedCode.equals(code)) {
        return "redirect:/verify?error=wrong";
    }
    
    // Create the user
    User user = new User();
    user.setName((String) session.getAttribute("reg_name"));
    user.setEmail((String) session.getAttribute("reg_email"));
    user.setPhoneNumber((String) session.getAttribute("reg_phone"));
    user.setPassword((String) session.getAttribute("reg_password"));
    user.setPublicId("USR-" + System.currentTimeMillis());
    user.setCreatedAt(LocalDateTime.now());
    user.setRole(roleRepository.findByName("STUDENT"));
    userRepository.save(user);
    
    // Clear session attributes
    session.removeAttribute("reg_name");
    session.removeAttribute("reg_email");
    session.removeAttribute("reg_phone");
    session.removeAttribute("reg_password");
    session.removeAttribute("reg_code");
    session.removeAttribute("reg_code_time");
    
    return "redirect:/login?verified";
}

    @GetMapping("/terms")
    public String terms() {
        return "terms";
    }

    @GetMapping("/resend-code")
    public String resendCode(HttpSession session) {
        String email = (String) session.getAttribute("reg_email");
        if (email == null) {
            return "redirect:/register";
        }
        String newCode = String.format("%06d", new Random().nextInt(999999));
        session.setAttribute("reg_code", newCode);
        session.setAttribute("reg_code_time", System.currentTimeMillis());
        try {
            emailService.sendVerificationCode(email, newCode);
        } catch (Exception e) {
            return "redirect:/verify?error=resend failed";
        }
        return "redirect:/verify?resend";
    }
}
