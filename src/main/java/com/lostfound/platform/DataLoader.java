package com.lostfound.platform;

import com.lostfound.platform.entity.Role;
import com.lostfound.platform.entity.Category;
import com.lostfound.platform.entity.Permission;

import com.lostfound.platform.repository.RoleRepository;
import com.lostfound.platform.repository.UserRepository;
import com.lostfound.platform.repository.CategoryRepository;
import com.lostfound.platform.repository.PermissionRepository;

import java.time.LocalDateTime;
import com.lostfound.platform.entity.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {

        // Create default categories if none exist
        if (categoryRepository.count() == 0) {
            categoryRepository.save(new Category("Electronics"));
            categoryRepository.save(new Category("Documents"));
            categoryRepository.save(new Category("Keys"));
            categoryRepository.save(new Category("Clothing"));
            categoryRepository.save(new Category("Bags"));
            categoryRepository.save(new Category("Books"));
            categoryRepository.save(new Category("Other"));
            System.out.println("Default categories added.");
        }

        // create the role if it do not exist
        if (roleRepository.count() == 0) {
            Role student = new Role();
            student.setName("STUDENT");
            roleRepository.save(student);

            Role staff = new Role();
            staff.setName("STAFF");
            roleRepository.save(staff);

            Role admin = new Role();
            admin.setName("ADMIN");
            roleRepository.save(admin);

            System.out.println("Roles added: STUDENT , STAFF , ADMIN ");
        }
        // Create permissions if they do not exist
        if (permissionRepository.count() == 0) {
            Permission submitReport = new Permission();
            submitReport.setName("SUBMIT_REPORT");
            permissionRepository.save(submitReport);

            Permission viewDashboard = new Permission();
            viewDashboard.setName("VIEW_DASHBOARD");
            permissionRepository.save(viewDashboard);

            Permission manageUsers = new Permission();
            manageUsers.setName("MANAGE_USERS");
            permissionRepository.save(manageUsers);

            Permission approveReports = new Permission();
            approveReports.setName("APPROVE_REPORTS");
            permissionRepository.save(approveReports);

            System.out.println("Permissions added: SUBMIT_REPORT , VIEW_DASHBOARD , MANAGE_USERS , APPROVE_REPORTS");
        }
        // Assign permissions to roles
        Role studentRole = roleRepository.findByName("STUDENT");
        Role staffRole = roleRepository.findByName("STAFF");
        Role adminRole = roleRepository.findByName("ADMIN");

        Permission submitReport = permissionRepository.findByName("SUBMIT_REPORT");
        Permission viewDashboard = permissionRepository.findByName("VIEW_DASHBOARD");
        Permission manageUsers = permissionRepository.findByName("MANAGE_USERS");
        Permission approveReports = permissionRepository.findByName("APPROVE_REPORTS");

        // Students gets only submit report permission
        if (studentRole.getPermissions().isEmpty()) {
            studentRole.getPermissions().add(submitReport);
            roleRepository.save(studentRole);
            System.out.println("Assigned SUBMIT_REPORT permission to STUDENT role");
        }
        // Staff gets view dashboard and submit report permissions
        if (staffRole.getPermissions().isEmpty()) {
            staffRole.getPermissions().add(viewDashboard);
            staffRole.getPermissions().add(submitReport);
            roleRepository.save(staffRole);
            System.out.println("Assigned VIEW_DASHBOARD and SUBMIT_REPORT permissions to STAFF role");
        }
        // Admin gets all permissions
        if (adminRole.getPermissions().isEmpty()) {
            adminRole.getPermissions().add(submitReport);
            adminRole.getPermissions().add(viewDashboard);
            adminRole.getPermissions().add(manageUsers);
            adminRole.getPermissions().add(approveReports);
            roleRepository.save(adminRole);
            System.out.println("Assigned all permissions to ADMIN role");
        }
        // Create default admin account if none exists
        if (userRepository.findByEmail("admin@lostfound.com") == null) {
            User admin = new User();
            admin.setName("Admin User");
            admin.setEmail("admin@lostfound.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setPublicId("ADMIN-001");
            admin.setPhoneNumber("00000000");
            admin.setCreatedAt(LocalDateTime.now());
            admin.setRole(roleRepository.findByName("ADMIN"));
            userRepository.save(admin);
            System.out.println("Default admin created: admin@lostfound.com / admin123");
        }

    }

}
