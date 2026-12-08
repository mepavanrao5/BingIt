
package com.pavan.bingit.model;

public class Player {

    private final int playerId;
    private final String playerName;
    private final BingoBoard bingoBoard;

    // Normal player gets a randomized board
    public Player(int playerId, String playerName) {

        this(playerId, playerName, new BingoBoard());
    }

    // Allows a predefined board to be supplied
    public Player(int playerId, String playerName, BingoBoard bingoBoard) {

        this.playerId = playerId;
        this.playerName = playerName;
        this.bingoBoard = bingoBoard;
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public BingoBoard getBingoBoard() {
        return bingoBoard;
    }
}
