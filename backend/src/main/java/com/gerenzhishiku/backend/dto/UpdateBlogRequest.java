package com.gerenzhishiku.backend.dto;

import lombok.Data;

@Data
public class UpdateBlogRequest {
    private String title;
    private String content;
    private String summary;
    private String coverImage;
    private Boolean isPublished;
    private String category;
}
