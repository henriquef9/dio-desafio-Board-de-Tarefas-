package org.example.dto;

import java.time.OffsetDateTime;

public record BoardColumnTimeDTO(
        Long id,
        String name,
        OffsetDateTime enteredAt,
        Long durationSeconds
) {
}
