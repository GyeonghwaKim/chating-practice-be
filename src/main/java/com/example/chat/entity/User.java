package com.example.chat.entity;


import jakarta.persistence.*;
import lombok.Builder;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name ="users")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true,length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 50)
    private String nickname;

    @Column(name="created_at")
    private LocalDateTime createdAt;

    //DB에 저장되기 직전에 실행하는 메서드
    @PrePersist
    protected void onCreate(){
        createdAt = LocalDateTime.now();
    }

}
