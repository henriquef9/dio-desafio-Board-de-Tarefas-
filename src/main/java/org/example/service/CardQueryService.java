package org.example.service;

import lombok.AllArgsConstructor;
import org.example.dto.*;
import org.example.persistence.dao.CardDAO;
import org.example.persistence.entity.BoardColumnEntity;
import org.example.persistence.entity.CardEntity;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
public class CardQueryService {

    private final Connection connection;


    public Optional<CardDetailsDTO> findById(final Long id) throws SQLException {
        var dao = new CardDAO(connection);
        return dao.findById(id);
    }

    public Optional<List<CardReportTimeDetailsDTO>> showBoardCardReportTime(final Long id) throws SQLException {
        var dao = new CardDAO(connection);
        return  dao.getCardsColumnsTimeByBoardId(id);
    }

    public Optional<List<CardReportBlockDetailsDTO>> showBoardCardReportBlock(final Long id) throws SQLException {
        var dao = new CardDAO(connection);
        return  dao.getCardsBlocksByBoardId(id);
    }

}
