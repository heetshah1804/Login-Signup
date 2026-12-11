package org.spark.loginsignup.entity;


import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private  long id ;

    @Column(nullable = false)
    private String name ;

    @Column(nullable = false , unique = true)
    private String email ;

    @Column(nullable = false)
    private String password ;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role ;

}
