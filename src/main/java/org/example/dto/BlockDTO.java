package org.example.dto;

import java.time.OffsetDateTime;

public record BlockDTO(
        Long id,
        String blockReason,
        String unblockReason,
        OffsetDateTime blockedAt,
        OffsetDateTime unblockedAt,
        Long durationSeconds
) {
}
