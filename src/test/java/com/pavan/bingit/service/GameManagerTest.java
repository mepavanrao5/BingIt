
package com.pavan.bingit.service;

import com.pavan.bingit.model.BingoBoard;
import com.pavan.bingit.model.Player;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameManagerTest {

    private Player player1;
    private Player player2;
    private GameManager game;

    @BeforeEach
    void setUp() {

        player1 = new Player(1, "Pavan");
        player2 = new Player(2, "Player 2");

        game = new GameManager(player1, player2);
    }

    @Test
    void firstPlayerShouldStartTheGame() {

        assertEquals(player1, game.getCurrentPlayer());
    }

    @Test
    void turnsShouldAlternateAfterValidCalls() {

        game.callNumber(5);

        assertEquals(player2, game.getCurrentPlayer());

        game.callNumber(10);

        assertEquals(player1, game.getCurrentPlayer());
    }

    @Test
    void invalidNumberShouldNotChangeTurn() {

        game.callNumber(30);

        assertEquals(player1, game.getCurrentPlayer());
        assertFalse(game.getCalledNumbers().contains(30));
    }

    @Test
    void duplicateNumberShouldNotChangeTurn() {

        game.callNumber(5);

        assertEquals(player2, game.getCurrentPlayer());

        game.callNumber(5);

        assertEquals(player2, game.getCurrentPlayer());
    }

    @Test
    void gameShouldInitiallyBeActive() {

        assertFalse(game.isGameOver());
    }

    @Test
    void firstPlayerShouldWinWhenTheyCompleteFiveLines() {

        player1 = new Player(
                1, "Pavan",
                new BingoBoard(createFirstBoard())
        );

        player2 = new Player(
                2, "Player 2",
                new BingoBoard(createSecondBoard())
        );

        game = new GameManager(player1, player2);

        playWinningNumbers();

        assertTrue(game.isGameOver());
        assertEquals("Pavan WINS!", game.getResult());
        assertTrue(game.getPlayer1Lines() >= 5);
        assertTrue(game.getPlayer2Lines() < 5);
    }

    @Test
    void gameShouldBeDrawWhenBothPlayersCompleteFiveLinesTogether() {

        int[][] layout = createFirstBoard();

        player1 = new Player(
                1, "Pavan",
                new BingoBoard(layout)
        );

        player2 = new Player(
                2, "Player 2",
                new BingoBoard(layout)
        );

        game = new GameManager(player1, player2);

        playWinningNumbers();

        assertTrue(game.isGameOver());
        assertEquals("It's a DRAW!", game.getResult());
        assertTrue(game.getPlayer1Lines() >= 5);
        assertTrue(game.getPlayer2Lines() >= 5);
    }

    @Test
    void gameShouldRejectMovesAfterItEnds() {

        int[][] layout = createFirstBoard();

        player1 = new Player(
                1, "Pavan",
                new BingoBoard(layout)
        );

        player2 = new Player(
                2, "Player 2",
                new BingoBoard(layout)
        );

        game = new GameManager(player1, player2);

        playWinningNumbers();

        int previousNumberCount = game.getCalledNumbers().size();
        Player previousPlayer = game.getCurrentPlayer();

        game.callNumber(22);

        assertEquals(previousNumberCount, game.getCalledNumbers().size());
        assertEquals(previousPlayer, game.getCurrentPlayer());
        assertTrue(game.isGameOver());
    }

    private void playWinningNumbers() {

        for (int number = 1; number <= 17; number++) {
            game.callNumber(number);
        }

        game.callNumber(21);
    }

    private int[][] createFirstBoard() {

        return new int[][]{
                {1, 2, 3, 4, 5},
                {6, 7, 8, 9, 10},
                {11, 12, 13, 14, 15},
                {16, 17, 18, 19, 20},
                {21, 22, 23, 24, 25}
        };
    }

    private int[][] createSecondBoard() {

        int[][] board = new int[5][5];

        // Numbers not called during the winning sequence
        int[] uncalledNumbers = {18, 19, 20, 23, 24, 25};

        // Positions that keep every line incomplete
        int[][] reservedPositions = {
                {0, 0},
                {1, 1},
                {2, 2},
                {3, 3},
                {4, 4},
                {0, 4}
        };

        for (int i = 0; i < reservedPositions.length; i++) {

            int row = reservedPositions[i][0];
            int col = reservedPositions[i][1];

            board[row][col] = uncalledNumbers[i];
        }

        List<Integer> calledNumbers = new ArrayList<>();

        for (int number = 1; number <= 25; number++) {

            if (number != 18 &&
                    number != 19 &&
                    number != 20 &&
                    number != 23 &&
                    number != 24 &&
                    number != 25) {

                calledNumbers.add(number);
            }
        }

        int index = 0;

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {

                if (board[i][j] == 0) {
                    board[i][j] = calledNumbers.get(index++);
                }
            }
        }

        return board;
    }
}
