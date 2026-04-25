package com.gerenzhishiku.backend.dto;

import lombok.Data;
import java.util.List;

@Data
public class CreateNoteRequest {
    private String title;
    private String content;
    private Boolean isPinned;
    private List<Long> tagIds;
}
