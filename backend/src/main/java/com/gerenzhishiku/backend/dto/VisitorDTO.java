package com.gerenzhishiku.backend.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class VisitorDTO {
    private Long id;
    private String nickname;
    private String email;
    private String avatar;
    private String website;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
}
