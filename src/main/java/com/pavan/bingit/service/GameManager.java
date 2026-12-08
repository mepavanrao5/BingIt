
package com.pavan.bingit.service;

import com.pavan.bingit.model.Player;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class GameManager {

    private final Player player1;
    private final Player player2;

    private Player currentPlayer;

    private final Set<Integer> calledNumbers = new HashSet<>();

    private boolean gameOver = false;
    private String result = "";

    public GameManager(Player player1, Player player2) {
        this.player1 = player1;
        this.player2 = player2;
        this.currentPlayer = player1;
    }

    public void callNumber(int number) {

        if (gameOver) {
            System.out.println("Game is already over!");
            return;
        }

        if (number < 1 || number > 25) {
            System.out.println("Invalid number! Choose between 1 and 25.");
            return;
        }

        if (calledNumbers.contains(number)) {
            System.out.println("Number already called! Choose another number.");
            return;
        }

        calledNumbers.add(number);

        System.out.println("\n" + currentPlayer.getPlayerName()
                + " called: " + number);

        player1.getBingoBoard().markNumber(number);
        player2.getBingoBoard().markNumber(number);

        int player1Lines = player1.getBingoBoard().countCompletedLines();
        int player2Lines = player2.getBingoBoard().countCompletedLines();

        System.out.println("\n---------- SCORE ----------");

        System.out.println(player1.getPlayerName()
                + ": " + player1Lines + "/5 lines");

        System.out.println(player2.getPlayerName()
                + ": " + player2Lines + "/5 lines");

        if (player1Lines >= 5 && player2Lines >= 5) {

            result = "It's a DRAW!";

        } else if (player1Lines >= 5) {

            result = player1.getPlayerName() + " WINS!";

        } else if (player2Lines >= 5) {

            result = player2.getPlayerName() + " WINS!";
        }

        if (!result.isEmpty()) {
            gameOver = true;
            System.out.println("\n========================");
            System.out.println(result);
            System.out.println("========================");
        } else {
            switchTurn();
        }
    }

    private void switchTurn() {
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public Set<Integer> getCalledNumbers() {
        return Collections.unmodifiableSet(calledNumbers);
    }

    public String getResult() {
        return result;
    }

    public int getPlayer1Lines() {
        return player1.getBingoBoard().countCompletedLines();
    }

    public int getPlayer2Lines() {
        return player2.getBingoBoard().countCompletedLines();
    }
}
