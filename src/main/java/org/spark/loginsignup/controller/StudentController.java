package org.spark.loginsignup.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student") // Protected by SecurityConfig: ONLY ROLE_STUDENT allowed!
public class StudentController {

    // GET http://localhost:8080/api/student/dashboard
    @GetMapping("/dashboard")
    public ResponseEntity<String> getDashboard(Authentication authentication) {
        // 'authentication.getName()' grabs the email that JwtAuthFilter placed in SecurityContext!
        String studentEmail = authentication.getName();
        return ResponseEntity.ok("Welcome to the Student Dashboard, " + studentEmail + "! Your JWT worked.");
    }

    // GET http://localhost:8080/api/student/courses
    @GetMapping("/courses")
    public ResponseEntity<String> getCourses() {
        return ResponseEntity.ok("Here are your enrolled courses: Java, Spring Boot, DSA.");
    }
}