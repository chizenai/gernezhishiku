package com.gerenzhishiku.backend.dto;

import lombok.Data;

@Data
public class CreateCommentRequest {
    private String content;
    private Long blogId;
    private Long parentId;
    private String nickname;
    private String email;
    private String website;
}
