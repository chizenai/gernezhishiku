package com.gerenzhishiku.backend.dto;

import lombok.Data;

@Data
public class VisitorRegisterRequest {
    private String nickname;
    private String email;
    private String password;
    private String website;
}
