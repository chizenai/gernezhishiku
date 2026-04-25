package com.gerenzhishiku.backend.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BlogDTO {
    private Long id;
    private String title;
    private String content;
    private String summary;
    private String coverImage;
    private Boolean isPublished;
    private Integer viewCount;
    private Integer likeCount;
    private String category;
    private UserDTO author;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime publishedAt;
    private Long commentCount;
}
