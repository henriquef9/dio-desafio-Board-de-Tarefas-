--liquibase formatted sql
--changeset henrique:202508261629
--comment: blocks table create

CREATE TABLE CARDS_MOVEMENTS (
        id BIGINT AUTO_INCREMENT PRIMARY KEY,
        card_id BIGINT NOT NULL,
        board_column_id BIGINT NOT NULL,
        entered_at TIMESTAMP NOT NULL,
        exited_at TIMESTAMP NULL,
        CONSTRAINT cards__cards_movements_fk FOREIGN KEY (card_id) REFERENCES CARDS(id),
        CONSTRAINT boards_columns__cards_movements_fk FOREIGN KEY (board_column_id) REFERENCES BOARDS_COLUMNS(id)
) ENGINE=InnoDB;