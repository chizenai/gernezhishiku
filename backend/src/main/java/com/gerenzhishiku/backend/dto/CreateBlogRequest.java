package com.gerenzhishiku.backend.dto;

import lombok.Data;
import java.util.List;

@Data
public class CreateBlogRequest {
    private String title;
    private String content;
    private String summary;
    private String coverImage;
    private Boolean isPublished;
    private String category;
    private List<Long> tagIds;
}
