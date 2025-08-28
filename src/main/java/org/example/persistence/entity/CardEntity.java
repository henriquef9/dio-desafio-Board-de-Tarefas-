package org.example.persistence.entity;

import lombok.Data;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Data
public class CardEntity {

    private Long id;
    private String title;
    private String description;

    private BoardColumnEntity boardColumn = new BoardColumnEntity();

    @ToString.Exclude
    private List<CardMovementEntity> cardMovement = new ArrayList<>();

}
