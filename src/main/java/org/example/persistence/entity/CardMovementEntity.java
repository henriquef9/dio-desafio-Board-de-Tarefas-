package org.example.persistence.entity;

import lombok.Data;
import lombok.ToString;


import java.time.OffsetDateTime;

@Data
public class CardMovementEntity {

    private Long id;
    private OffsetDateTime enteredAt;
    private OffsetDateTime exitedAt;

    private CardEntity card;
    private BoardColumnEntity boardColumn;

}
