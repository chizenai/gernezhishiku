package com.gerenzhishiku.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "visitors")
public class Visitor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, length = 50)
    private String nickname;
    
    @Column(length = 100)
    private String email;
    
    @Column(length = 500)
    private String avatar;
    
    @Column(length = 200)
    private String website;
    
    @Column(length = 255)
    private String password;
    
    @Column(length = 100)
    private String sessionId;
    
    @Column(length = 45)
    private String lastIp;
    
    @Column(name = "is_banned")
    private Boolean isBanned = false;
    
    @OneToMany(mappedBy = "visitor", cascade = CascadeType.ALL)
    private List<Comment> comments = new ArrayList<>();
    
    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
