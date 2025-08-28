package org.example.persistence.dao;

import com.mysql.cj.jdbc.StatementImpl;
import lombok.AllArgsConstructor;
import org.example.persistence.entity.CardMovementEntity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.OffsetDateTime;

import static org.example.persistence.converter.OffsetDateTimeConverter.toTimestamp;

@AllArgsConstructor
public class CardMovementDAO {

    private Connection connection;

    public void registerEnteredColumn(final Long cardId, final Long boardColumnId) throws SQLException {

        var sql = "INSERT INTO CARDS_MOVEMENTS (card_id, board_column_id, entered_at) VALUES (?, ?, ?)";

        try(PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, cardId);
            statement.setLong(2, boardColumnId);
            statement.setTimestamp(3, toTimestamp(OffsetDateTime.now()));
            statement.executeUpdate();
        }

    }

    public void registerExitedColumn(final Long cardId, final Long boardColumnId) throws SQLException {

        var sql = "UPDATE CARDS_MOVEMENTS SET exited_at = ? WHERE card_id = ? and board_column_id = ? and exited_at IS NULL";

        try(PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, toTimestamp(OffsetDateTime.now()));
            statement.setLong(2, cardId);
            statement.setLong(3, boardColumnId);
            statement.executeUpdate();
        }

    }




}
