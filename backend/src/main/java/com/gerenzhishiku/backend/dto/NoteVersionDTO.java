package com.gerenzhishiku.backend.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NoteVersionDTO {
    private Long id;
    private String title;
    private String content;
    private Integer versionNumber;
    private Boolean isDraft;
    private LocalDateTime createdAt;
}
