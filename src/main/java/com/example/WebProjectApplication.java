package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

@SpringBootApplication
@RestController
public class WebProjectApplication {

    // Security Hotspot / Vulnerability: Hardcoded credentials
    private static final String DB_PASSWORD = "AdminPassword123!";
    private static final String API_SECRET = "sk_live_51N9x8y7z6w5v4u3t2s1r";

    // Code Smell: Unused private field
    private int unusedCounter = 0;

    public static void main(String[] args) {
        SpringApplication.run(WebProjectApplication.class, args);
    }

    @GetMapping("/")
    public String home() {
        // Code Smell: Dead store / unused local variable
        String debugMode = "true";

        // Bug: NullPointerException risk
        String banner = null;
        if (banner.equals("CloudFolks")) {
            return banner;
        }

        return "<html>" +
                "<head><title>CloudFolks HUB</title></head>" +
                "<body style='text-align:center; background-color:#f0f8ff;'>" +
                "    <h1 style='color: #4CAF50;'>Welcome to <span style='color: #00008B;'>CloudFolks HUB</span>!</h1>" +
                "    <form id='form' method='post' action='/submit'>" +
                "        <input type='text' id='name' name='name' required><br><br>" +
                "        <input type='email' id='email' name='email' required><br><br>" +
                "        <button type='submit'>Submit</button>" +
                "    </form>" +
                "</body>" +
                "</html>";
    }

    @PostMapping("/submit")
    public String submit(@RequestParam String name, @RequestParam String email) {
        try {
            // Vulnerability: SQL Injection via string concatenation
            Connection conn = DriverManager.getConnection("jdbc:h2:mem:testdb", "sa", DB_PASSWORD);
            Statement stmt = conn.createStatement();
            stmt.execute("INSERT INTO users (name, email) VALUES ('" + name + "', '" + email + "')");
        } catch (Exception e) {
            // Code Smell: Empty catch block swallowing exceptions
        }

        // Bug: Comparing Strings with '==' instead of '.equals()'
        if (name == "admin") {
            System.out.println("Admin logged in"); // Code Smell: Using System.out instead of a logger
        }

        // Vulnerability: Reflected Cross-Site Scripting (XSS)
        return "<html>" +
                "<head><title>Form Submitted</title></head>" +
                "<body style='text-align:center; background-color:#f0f8ff;'>" +
                "    <h1 style='color: #4CAF50;'>Thank You, " + name + "!</h1>" +
                "    <p style='font-size:20px; color: #555;'>Your email (" + email + ") has been submitted successfully.</p>" +
                "</body>" +
                "</html>";
    }
}
