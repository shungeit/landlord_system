package com.landlord.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String role = "TENANT"; // ADMIN or TENANT

    @Column(name = "room_id")
    private String roomId; // for TENANT role

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
