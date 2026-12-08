
package com.pavan.bingit.service;

import com.pavan.bingit.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
}
