package com.example.hallmgmt;

import com.example.hallmgmt.entity.Admin;
import com.example.hallmgmt.service.AdminService;
import com.example.hallmgmt.service.StudentService;
import com.example.hallmgmt.service.GroupService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class HallManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(HallManagementApplication.class, args);
    }

    @Bean
    CommandLineRunner seedData(AdminService adminService, StudentService studentService, GroupService groupService) {
        return args -> {
            try {
                // Create seed admin data
                if (adminService.findByEmail("admin1@hall.edu").isEmpty()) {
                    Admin admin1 = new Admin();
                    admin1.setName("Provost");
                    admin1.setEmail("admin1@hall.edu");
                    admin1.setPhone("12345678901");
                    admin1.setPassword("Admin@123");
                    adminService.createAdmin(admin1);
                    System.out.println("Created admin1@hall.edu");
                }
                
                if (adminService.findByEmail("admin2@hall.edu").isEmpty()) {
                    Admin admin2 = new Admin();
                    admin2.setName("Assistant Provost");
                    admin2.setEmail("admin2@hall.edu");
                    admin2.setPhone("12345678902");
                    admin2.setPassword("Admin@123");
                    adminService.createAdmin(admin2);
                    System.out.println("Created admin2@hall.edu");
                }
                
            
            } catch (Exception e) {
                System.err.println("Error during seed data initialization: " + e.getMessage());
                e.printStackTrace();
                
            }
        };
    }
}
