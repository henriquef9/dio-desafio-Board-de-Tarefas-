package org.example.ui;

import lombok.AllArgsConstructor;
import org.example.dto.BoardColumnInfoDTO;
import org.example.persistence.entity.BoardColumnEntity;
import org.example.persistence.entity.BoardEntity;
import org.example.persistence.entity.CardEntity;
import org.example.service.BoardColumnQueryService;
import org.example.service.BoardQueryService;
import org.example.service.CardQueryService;
import org.example.service.CardService;

import java.sql.SQLException;
import java.util.Scanner;

import static org.example.persistence.config.ConnectionConfig.getConnection;

@AllArgsConstructor
public class BoardMenu {


    private final Scanner scanner = new Scanner(System.in).useDelimiter("\n");

    private final BoardEntity entity;

    public void execute() {

        try {
            System.out.printf("Bem vindo ao board %s, selecione a operação desejada\n", entity.getId());
            var option = -1;
            while (option != 9) {
                System.out.println("1 - Criar um card");
                System.out.println("2 - Mover um card");
                System.out.println("3 - Bloquear um card");
                System.out.println("4 - Desbloquear um card");
                System.out.println("5 - Cancelar um card");
                System.out.println("6 - Ver board");
                System.out.println("7 - Ver coluna com cards");
                System.out.println("8 - Ver card");
                System.out.println("9 - Relatório de Cards");
                System.out.println("10 - Relatório de Cards Bloqueados");
                System.out.println("11 - Voltar para o menu anterior um card");
                System.out.println("12 - Sair");
                option = scanner.nextInt();
                switch (option) {
                    case 1 -> createCard();
                    case 2 -> moveCardToNextColumn();
                    case 3 -> blockCard();
                    case 4 -> unblockCard();
                    case 5 -> cancelCard();
                    case 6 -> showBoard();
                    case 7 -> showColumn();
                    case 8 -> showCard();
                    case 9 -> showCardsTimeReport();
                    case 10 -> showCardsBlockReport();
                    case 11 -> System.out.println("Voltando para o menu anterior");
                    case 12 -> System.exit(0);
                    default -> System.out.println("Opção inválida, informe uma opção do menu");
                }
            }
        }catch (SQLException ex){
            ex.printStackTrace();
            System.exit(0);
        }
    }

    private void createCard() throws SQLException{
        var card = new CardEntity();
        System.out.println("Informe o título do card");
        card.setTitle(scanner.next());
        System.out.println("Informe a descrição do card");
        card.setDescription(scanner.next());
        card.setBoardColumn(entity.getInitialColumn());
        try(var connection = getConnection()){
            new CardService(connection).create(card);
        }
    }

    private void moveCardToNextColumn() throws SQLException {
        System.out.println("Informe o id do card que deseja mover para a próxima coluna");
        var cardId = scanner.nextLong();
        var boardColumnsInfo = entity.getBoardColumns().stream()
                .map(bc -> new BoardColumnInfoDTO(bc.getId(), bc.getOrder(), bc.getKind()))
                .toList();
        try(var connection = getConnection()){
            new CardService(connection).moveToNextColumn(cardId, boardColumnsInfo);
        } catch (RuntimeException ex){
            System.out.println(ex.getMessage());
        }
    }

    private void blockCard() throws SQLException {
        System.out.println("Informe o id do card que será bloqueado");
        var cardId = scanner.nextLong();
        System.out.println("Informe o motivo do bloqueio do card");
        var reason = scanner.next();
        var boardColumnsInfo = entity.getBoardColumns().stream()
                .map(bc -> new BoardColumnInfoDTO(bc.getId(), bc.getOrder(), bc.getKind()))
                .toList();
        try(var connection = getConnection()){
            new CardService(connection).block(cardId, reason, boardColumnsInfo);
        } catch (RuntimeException ex){
            System.out.println(ex.getMessage());
        }
    }

    private void unblockCard() throws SQLException {
        System.out.println("Informe o id do card que será desbloqueado");
        var cardId = scanner.nextLong();
        System.out.println("Informe o motivo do desbloqueio do card");
        var reason = scanner.next();
        try(var connection = getConnection()){
            new CardService(connection).unblock(cardId, reason);
        } catch (RuntimeException ex){
            System.out.println(ex.getMessage());
        }
    }

    private void cancelCard() throws SQLException {
        System.out.println("Informe o id do card que deseja mover para a coluna de cancelamento");
        var cardId = scanner.nextLong();
        var cancelColumn = entity.getCancelColumn();
        var boardColumnsInfo = entity.getBoardColumns().stream()
                .map(bc -> new BoardColumnInfoDTO(bc.getId(), bc.getOrder(), bc.getKind()))
                .toList();
        try(var connection = getConnection()){
            new CardService(connection).cancel(cardId, cancelColumn.getId(), boardColumnsInfo);
        } catch (RuntimeException ex){
            System.out.println(ex.getMessage());
        }
    }

    private void showBoard() throws SQLException {
        try(var connection = getConnection()){
            var optional = new BoardQueryService(connection).showBoardDetails(entity.getId());
            optional.ifPresent(b -> {
                System.out.printf("Board [%s,%s]\n", b.id(), b.name());
                b.columns().forEach(c ->
                        System.out.printf("Coluna [%s] tipo: [%s] tem %s cards\n", c.name(), c.kind(), c.cardsAmount())
                );
            });
        }
    }

    private void showColumn() throws SQLException {
        var columnsIds = entity.getBoardColumns().stream().map(BoardColumnEntity::getId).toList();
        var selectedColumnId = -1L;
        while (!columnsIds.contains(selectedColumnId)){
            System.out.printf("Escolha uma coluna do board %s pelo id\n", entity.getName());
            entity.getBoardColumns().forEach(c -> System.out.printf("%s - %s [%s]\n", c.getId(), c.getName(), c.getKind()));
            selectedColumnId = scanner.nextLong();
        }
        try(var connection = getConnection()){
            var column = new BoardColumnQueryService(connection).findById(selectedColumnId);
            column.ifPresent(co -> {
                System.out.printf("Coluna %s tipo %s\n", co.getName(), co.getKind());
                co.getCards().forEach(ca -> System.out.printf("Card %s - %s\nDescrição: %s",
                        ca.getId(), ca.getTitle(), ca.getDescription()));
            });
        }
    }

    private void showCard() throws SQLException {
        System.out.println("Informe o id do card que deseja visualizar");
        var selectedCardId = scanner.nextLong();
        try(var connection  = getConnection()){
            new CardQueryService(connection).findById(selectedCardId)
                    .ifPresentOrElse(
                            c -> {
                                System.out.printf("Card %s - %s.\n", c.id(), c.title());
                                System.out.printf("Descrição: %s\n", c.description());
                                System.out.println(c.blocked() ?
                                        "Está bloqueado. Motivo: " + c.blockReason() :
                                        "Não está bloqueado");
                                System.out.printf("Já foi bloqueado %s vezes\n", c.blocksAmount());
                                System.out.printf("Está no momento na coluna %s - %s\n", c.columnId(), c.columnName());
                            },
                            () -> System.out.printf("Não existe um card com o id %s\n", selectedCardId));
        }
    }

    private void showCardsTimeReport() throws SQLException {

        try(var connection = getConnection()){
            var optional = new CardQueryService(connection).showBoardCardReportTime(entity.getId());

            if (optional.isPresent()){
                System.out.printf("Relatório de Tempo das Tarefas \n");

                optional.get().forEach(
                        c -> {

                            System.out.printf("Id: " + c.id() +"\n");
                            System.out.printf("Título: "+ c.title() +"\n");
                            System.out.printf("Descrição: "+ c.description() +"\n");
                            var timeCompletion = c.completionTime(entity.getFinalColumn().getId());
                            if(timeCompletion != null){
                                System.out.printf("Tempo de conclusão: "+formattedTimeReport(timeCompletion) +"\n");
                            }else{
                                System.out.printf("Tarefa não finalizada \n");
                            }

                            System.out.printf("Tempo de permanência em colunas em segundos: \n");
                            c.detailsColumns().forEach(
                                    bc -> {
                                        System.out.printf("Coluna "+ bc.name()+": "+formattedTimeReport(bc.durationSeconds()) +"\n");
                                    }
                            );

                        }
                );

            }

        }

    }

    private void showCardsBlockReport() throws SQLException {

        try(var connection = getConnection()){
            var optional = new CardQueryService(connection).showBoardCardReportBlock(entity.getId());

            if (optional.isPresent()){
                System.out.printf("Relatório de Tarefas bloqueadas \n");

                optional.get().forEach(
                        c -> {

                            System.out.printf("Id: " + c.id() +"\n");
                            System.out.printf("Título: "+ c.title() +"\n");
                            System.out.printf("Descrição: "+ c.description() +"\n");

                            System.out.printf("Bloqueios : \n");
                            c.detailsBlock().forEach(
                                    b -> {
                                        System.out.printf("Bloque id: "+b.id()+"\n");
                                        System.out.printf("justificativa do bloqueio: \n");
                                        System.out.printf(b.blockReason() + "\n");
                                        if(b.unblockReason() != null){
                                            System.out.printf("justificativa do desbloqueio: \n");
                                            System.out.printf(b.blockReason() + "\n");
                                        }
                                        System.out.printf("Tempo bloqueado: "+ formattedTimeReport(b.durationSeconds()) +"\n");
                                    }
                            );

                        }
                );

            }

        }

    }

    private String formattedTimeReport(final Long time) {

        var hours = time / 3600;
        var minutes = time % 3600 / 60;
        var seconds = ((time % 3600) % 60);

        return (hours < 9 ? "0"+hours : hours)  + ":" + (minutes < 9 ? "0"+minutes : minutes) + ":" + (seconds < 9 ? "0"+seconds : seconds);


    }


}
