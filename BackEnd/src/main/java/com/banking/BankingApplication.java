package com.banking;

import com.banking.entity.Admin;
import com.banking.entity.User;
import com.banking.enums.UserRole;
import com.banking.repository.AdminRepository;
import com.banking.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class BankingApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankingApplication.class, args);
    }

    /*
    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository,
                                   AdminRepository adminRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                User user = User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .email("admin@bank.com")
                        .role(UserRole.ADMIN)
                        .build();

                Admin admin = Admin.builder()
                        .name("System Admin")
                        .user(user)
                        .build();

                adminRepository.save(admin);
                System.out.println("=================================================");
                System.out.println("Default Admin account created successfully!");
                System.out.println("Username: admin");
                System.out.println("Password: admin123");
                System.out.println("=================================================");
            }
        };
    }
    */
}
