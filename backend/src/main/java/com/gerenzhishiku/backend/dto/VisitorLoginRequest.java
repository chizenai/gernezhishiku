package com.gerenzhishiku.backend.dto;

import lombok.Data;

@Data
public class VisitorLoginRequest {
    private String nickname;
    private String password;
}
