package org.example.persistence.dao;

import com.mysql.cj.jdbc.StatementImpl;
import lombok.AllArgsConstructor;
import org.example.dto.*;
import org.example.persistence.entity.CardEntity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.util.Objects.nonNull;
import static org.example.persistence.converter.OffsetDateTimeConverter.toOffsetDateTime;

@AllArgsConstructor
public class CardDAO {

    private Connection connection;

    public CardEntity insert(final CardEntity entity) throws SQLException {

        var sql = "INSERT INTO CARDS (title, description, board_column_id) VALUES (?, ?, ?)";

        try(PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, entity.getTitle());
            statement.setString(2, entity.getDescription());
            statement.setLong(3, entity.getBoardColumn().getId());
            statement.executeUpdate();
            if (statement instanceof StatementImpl impl) {
                entity.setId(impl.getLastInsertID());
            }
        }

        return entity;
    }

    public void moveToColumn(final Long columnId, final Long cardId) throws SQLException {

        var sql = "UPDATE CARDS SET board_column_id = ? WHERE id = ?";

        try(PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, columnId);
            statement.setLong(2, cardId);
            statement.executeUpdate();

        }

    }

    public Optional<CardDetailsDTO> findById(final Long id) throws SQLException {
        var sql =
                """
                SELECT c.id,
                       c.title,
                       c.description,
                       b.blocked_at,
                       b.block_reason,
                       c.board_column_id,
                       bc.name,
                       (SELECT COUNT(sub_b.id)
                               FROM BLOCKS sub_b
                              WHERE sub_b.card_id = c.id) blocks_amount
                  FROM CARDS c
                  LEFT JOIN BLOCKS b
                    ON c.id = b.card_id
                   AND b.unblocked_at IS NULL
                 INNER JOIN BOARDS_COLUMNS bc
                    ON bc.id = c.board_column_id
                  WHERE c.id = ?;
                """;
        try(var statement = connection.prepareStatement(sql)){
            statement.setLong(1, id);
            statement.executeQuery();
            var resultSet = statement.getResultSet();
            if (resultSet.next()){
                var dto = new CardDetailsDTO(
                        resultSet.getLong("c.id"),
                        resultSet.getString("c.title"),
                        resultSet.getString("c.description"),
                        nonNull(resultSet.getString("b.block_reason")),
                        toOffsetDateTime(resultSet.getTimestamp("b.blocked_at")),
                        resultSet.getString("b.block_reason"),
                        resultSet.getInt("blocks_amount"),
                        resultSet.getLong("c.board_column_id"),
                        resultSet.getString("bc.name")
                );
                return Optional.of(dto);
            }
        }
        return Optional.empty();
    }

    public Optional<List<CardReportTimeDetailsDTO>> getCardsColumnsTimeByBoardId(final Long boardId) throws SQLException {

        List<CardReportTimeDetailsDTO> dtos = new ArrayList<>();

        var sql = "SELECT c.id as card_id, c.title, c.description, cm.board_column_id, bc.name , cm.entered_at ,TIMESTAMPDIFF(SECOND, cm.entered_at, IFNULL(cm.exited_at, NOW())) AS duration_seconds FROM CARDS as c \n" +
                "\tINNER JOIN CARDS_MOVEMENTS as cm ON c.id = cm.card_id \n" +
                "    INNER JOIN BOARDS_COLUMNS as bc ON cm.board_column_id = bc.id where bc.board_id = ?";

        try(var statement = connection.prepareStatement(sql)) {

            statement.setLong(1, boardId);
            statement.executeQuery();
            var resultSet = statement.getResultSet();

            while (resultSet.next()) {
                Long cardId = resultSet.getLong("card_id");

                CardReportTimeDetailsDTO dtoCardReportTimeDetails = dtos.stream()
                        .filter(d -> d.id().equals(cardId))
                        .findFirst()
                        .orElse(null);

                if (dtoCardReportTimeDetails == null) {
                    dtoCardReportTimeDetails = new CardReportTimeDetailsDTO(
                            cardId,
                            resultSet.getString("title"),
                            resultSet.getString("description"),
                            new ArrayList<>()
                    );
                    dtos.add(dtoCardReportTimeDetails);
                }

                var colTime = new BoardColumnTimeDTO(
                        resultSet.getLong("board_column_id"),
                        resultSet.getString("name"),
                        toOffsetDateTime(resultSet.getTimestamp("entered_at")),
                        resultSet.getObject("duration_seconds") != null
                                ? resultSet.getLong("duration_seconds")
                                : null
                );

                dtoCardReportTimeDetails.detailsColumns().add(colTime);
            }

            return dtos.isEmpty() ? Optional.empty() : Optional.of(dtos);

        }

    }

    public Optional<List<CardReportBlockDetailsDTO>> getCardsBlocksByBoardId(final Long boardId) throws SQLException {

        List<CardReportBlockDetailsDTO> dtos = new ArrayList<>();

        var sql = "SELECT c.id as card_id, c.title, c.description ,b.id, b.block_reason, b.unblock_reason, b.blocked_at, b.unblocked_at ,timestampdiff(SECOND, b.blocked_at, IFNULL(b.unblocked_at, NOW())) as duration_seconds \n" +
                "\tFROM CARDS as c LEFT JOIN BLOCKS as b ON c.id = b.card_id inner join BOARDS_COLUMNS as bc ON c.board_column_id = bc.id where bc.board_id = ?;";

        try(var statement = connection.prepareStatement(sql)) {

            statement.setLong(1, boardId);
            statement.executeQuery();

            var resultSet = statement.getResultSet();

            while (resultSet.next()) {
                Long cardId = resultSet.getLong("card_id");

                CardReportBlockDetailsDTO dtoCardReportBlockDetails
                        = dtos.stream()
                        .filter(d -> d.id().equals(cardId))
                        .findFirst()
                        .orElse(null);

                if (dtoCardReportBlockDetails == null) {
                    dtoCardReportBlockDetails = new CardReportBlockDetailsDTO(
                            cardId,
                            resultSet.getString("title"),
                            resultSet.getString("description"),
                            new ArrayList<>()
                    );
                    dtos.add(dtoCardReportBlockDetails);
                }

                var block_id = resultSet.getLong("id");

                if(block_id != 0){

                    var block = new BlockDTO(
                            block_id,
                            resultSet.getString("block_reason"),
                            resultSet.getString("unblock_reason"),
                            toOffsetDateTime(resultSet.getTimestamp("blocked_at")),
                            toOffsetDateTime(resultSet.getTimestamp("unblocked_at")),
                            resultSet.getLong("duration_seconds")
                    );


                    dtoCardReportBlockDetails.detailsBlock().add(block);

                }

            }

            return dtos.isEmpty() ? Optional.empty() : Optional.of(dtos);

        }

    }


}
