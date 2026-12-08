package com.pavan.bingit.server;

import com.pavan.bingit.model.Player;
import com.pavan.bingit.service.GameManager;

public class GameRoom {

    private final int roomId;

    private final ClientHandler client1;
    private final ClientHandler client2;

    private final Player player1;
    private final Player player2;

    private final GameManager gameManager;
    private final RoomManager roomManager;

    private boolean abandoned = false;

    public GameRoom(
            int roomId,
            ClientHandler firstClient,
            ClientHandler secondClient,
            RoomManager roomManager) {

        this.roomId = roomId;

        this.client1 = firstClient;
        this.client2 = secondClient;

        this.roomManager = roomManager;

        this.player1 = new Player(
                firstClient.getPlayerId(),
                firstClient.getPlayerName()
        );

        this.player2 = new Player(
                secondClient.getPlayerId(),
                secondClient.getPlayerName()
        );

        this.gameManager = new GameManager(player1, player2);
    }

    public synchronized void callNumber(
            ClientHandler caller,
            int number) {

        if (abandoned) {
            caller.sendMessage(
                    "ERROR|Your opponent has disconnected."
            );
            return;
        }

        if (gameManager.isGameOver()) {
            caller.sendMessage(
                    "ERROR|The game has already ended."
            );
            return;
        }

        if (gameManager.getCurrentPlayer().getPlayerId()
                != caller.getPlayerId()) {

            caller.sendMessage("ERROR|It is not your turn.");
            return;
        }

        if (number < 1 || number > 25) {
            caller.sendMessage(
                    "ERROR|Choose a number between 1 and 25."
            );
            return;
        }

        if (gameManager.getCalledNumbers().contains(number)) {
            caller.sendMessage(
                    "ERROR|That number has already been called."
            );
            return;
        }

        gameManager.callNumber(number);

        sendGameUpdate(client1, number);
        sendGameUpdate(client2, number);

        // Remove the room after both players receive the final update.
        if (gameManager.isGameOver()) {
            roomManager.removeRoom(roomId, this);
        }
    }

    public synchronized void playerDisconnected(
            ClientHandler disconnectedPlayer) {

        System.out.println(
                "Disconnect detected for: "
                        + disconnectedPlayer.getPlayerName()
        );

        if (abandoned || gameManager.isGameOver()) {
            System.out.println("Room already finished.");
            return;
        }

        abandoned = true;

        ClientHandler opponent =
                disconnectedPlayer == client1 ? client2 : client1;

        opponent.sendMessage(
                "DISCONNECTED|Your opponent has left the game."
        );

        System.out.println(
                "Room " + roomId + ": "
                        + disconnectedPlayer.getPlayerName()
                        + " disconnected."
        );

        // Remove the abandoned room from the manager.
        roomManager.removeRoom(roomId, this);
    }

    private void sendGameUpdate(
            ClientHandler client,
            int calledNumber) {

        int player1Lines = gameManager.getPlayer1Lines();
        int player2Lines = gameManager.getPlayer2Lines();

        int nextPlayerId =
                gameManager.getCurrentPlayer().getPlayerId();

        boolean gameOver = gameManager.isGameOver();

        String result = gameManager.getResult();

        String board = getBoardForPlayer(client.getPlayerId());

        String message =
                "UPDATE|"
                        + calledNumber + "|"
                        + player1Lines + "|"
                        + player2Lines + "|"
                        + nextPlayerId + "|"
                        + gameOver + "|"
                        + result + "|"
                        + board;

        client.sendMessage(message);
    }

    public String getBoardForPlayer(int playerId) {

        if (player1.getPlayerId() == playerId) {
            return player1.getBingoBoard().toNetworkString();
        }

        if (player2.getPlayerId() == playerId) {
            return player2.getBingoBoard().toNetworkString();
        }

        throw new IllegalArgumentException(
                "Player not found in this room."
        );
    }

    public int getRoomId() {
        return roomId;
    }

    public GameManager getGameManager() {
        return gameManager;
    }
}