package com.gerenzhishiku.backend.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentDTO {
    private Long id;
    private String content;
    private Long blogId;
    private Long parentId;
    private String commenterName;
    private String commenterAvatar;
    private Boolean isVisitor;
    private Boolean isApproved;
    private Integer likeCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<CommentDTO> replies;
}
