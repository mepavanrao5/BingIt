
package com.pavan.bingit.model;

public class Player {

    private int playerId;
    private String playerName;
    private BingoBoard bingoBoard;

    public Player(int playerId, String playerName) {

        this.playerId = playerId;
        this.playerName = playerName;

        this.bingoBoard = new BingoBoard();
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
