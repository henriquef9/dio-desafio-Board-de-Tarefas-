package org.example.dto;

import java.util.List;

public record CardReportBlockDetailsDTO(
        Long id,
        String title,
        String description,
        List<BlockDTO> detailsBlock
) {
}
