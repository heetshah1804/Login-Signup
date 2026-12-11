package org.spark.loginsignup.service;

import lombok.RequiredArgsConstructor;
import org.spark.loginsignup.dto.AuthResponse;
import org.spark.loginsignup.dto.LoginRequest;
import org.spark.loginsignup.dto.RegisterRequest;
import org.spark.loginsignup.entity.Role;
import org.spark.loginsignup.entity.Student;
import org.spark.loginsignup.repositary.StudentRepositary;
import org.spark.loginsignup.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final StudentRepositary studentRepositary ;
    private final PasswordEncoder passwordEncoder ;
    private  final JwtService jwtService ;
    private  final AuthenticationManager authenticationManager ;

    //sign-up

    public AuthResponse registerStudent (RegisterRequest request)  {
        // check if email exsists

        if (studentRepositary.existsByEmail(request.getEmail())) {
            throw  new RuntimeException("email alrewady exsists") ;
        }

        Student student = Student.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.STUDENT)
                .build() ;

        // sabe the student

        studentRepositary.save(student) ;
        String jwtToken = jwtService.generateToken(student.getEmail() , student.getRole().name());
        return new AuthResponse(jwtToken,"Login sucessfull");
    }

    public AuthResponse loginStudent(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail() , request.getPassword())) ;

        Student student = studentRepositary.findByEmail(request.getEmail())
                .orElseThrow(()->new RuntimeException("Student not found ")) ;

        String jwtToken = jwtService.generateToken(student.getEmail() , student.getRole().name());
        return  new AuthResponse(jwtToken, "Login Sucessfull") ;
    }
}
