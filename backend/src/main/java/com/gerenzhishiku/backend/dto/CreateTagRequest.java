package com.gerenzhishiku.backend.dto;

import lombok.Data;

@Data
public class CreateTagRequest {
    private String name;
    private String color;
}
