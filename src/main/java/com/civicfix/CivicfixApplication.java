package com.civicfix;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.annotation.PostConstruct;

@SpringBootApplication
public class CivicfixApplication {

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public static void main(String[] args) {
        SpringApplication.run(CivicfixApplication.class, args);
    }

    @PostConstruct
    public void printAdminHash() {
        System.out.println("ADMIN_HASH = " + passwordEncoder.encode("admin123"));
    }

}
