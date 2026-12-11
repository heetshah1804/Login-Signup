package org.spark.loginsignup.security;

import lombok.RequiredArgsConstructor;
import org.spark.loginsignup.entity.Student;
import org.spark.loginsignup.repositary.StudentRepositary;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerUserDetailService implements UserDetailsService {
    private final StudentRepositary studentRepositary ;


    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Student student = studentRepositary.findByEmail(email)
                .orElseThrow(()->new UsernameNotFoundException("Student not found :"+email)) ;
        return new User(
                student.getEmail(),
                student.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_"+student.getRole().name()))
        ) ;
    }
}
