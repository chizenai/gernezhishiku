package com.gerenzhishiku.backend.dto;

import lombok.Data;
import java.util.List;

@Data
public class ReorderRequest {
    private List<Long> noteIds;
}
