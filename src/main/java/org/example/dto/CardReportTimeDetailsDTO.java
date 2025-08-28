package org.example.dto;

import java.util.List;

public record CardReportTimeDetailsDTO(
        Long id,
        String title,
        String description,
        List<BoardColumnTimeDTO> detailsColumns
) {

    public Long completionTime(Long finalColumnId) {
        long total = 0L;
        for (BoardColumnTimeDTO col : detailsColumns) {
            if (col.durationSeconds() != null) {
                total += col.durationSeconds();
            }

            if (col.id().equals(finalColumnId)) {
                return total;
            }
        }
        return null;
    }


}
