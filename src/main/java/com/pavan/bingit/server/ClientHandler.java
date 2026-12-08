
package com.pavan.bingit.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket clientSocket;
    private final RoomManager roomManager;

    private PrintWriter output;

    private int playerId;
    private int roomId;

    private String playerName;

    private volatile GameRoom gameRoom;

    public ClientHandler(
            Socket clientSocket,
            RoomManager roomManager) {

        this.clientSocket = clientSocket;
        this.roomManager = roomManager;
    }

    @Override
    public void run() {

        try (
                Socket socket = clientSocket;

                BufferedReader input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );

                PrintWriter writer = new PrintWriter(
                        socket.getOutputStream(), true
                )
        ) {

            output = writer;

            String joinMessage = input.readLine();

            if (joinMessage == null ||
                    !joinMessage.startsWith("JOIN|")) {

                sendMessage("ERROR|Invalid registration request.");
                return;
            }

            String name = joinMessage.substring(5).trim();

            if (!name.matches("[a-zA-Z0-9 ]{1,20}")) {

                sendMessage(
                        "ERROR|Name must contain 1 to 20 characters "
                                + "and only letters, numbers, or spaces."
                );

                return;
            }

            playerName = name;

            roomManager.registerPlayer(this, playerName);

            String message;

            while ((message = input.readLine()) != null) {

                if (message.equalsIgnoreCase("QUIT")) {
                    break;
                }

                String[] parts = message.split("\\|", -1);

                if (parts.length == 2 && parts[0].equals("CALL")) {

                    try {

                        int number = Integer.parseInt(parts[1]);

                        if (gameRoom == null) {
                            sendMessage("ERROR|You are not in a game room.");
                        } else {
                            gameRoom.callNumber(this, number);
                        }

                    } catch (NumberFormatException e) {

                        sendMessage("ERROR|Invalid number format.");
                    }

                } else {

                    sendMessage("ERROR|Invalid command format.");
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "Connection error: " + e.getMessage()
            );

        } finally {

            // Remove from matchmaking queue if still waiting
            roomManager.removeWaitingPlayer(this);

            // Notify opponent if this player was in an active game
            GameRoom currentRoom = gameRoom;

            if (currentRoom != null) {
                currentRoom.playerDisconnected(this);
            }

            System.out.println(playerName + " disconnected.");
        }
    }

    public synchronized void sendMessage(String message) {

        if (output != null) {
            output.println(message);
        }
    }

    public void setPlayerDetails(int playerId, String playerName) {

        this.playerId = playerId;
        this.playerName = playerName;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public void assignRoom(GameRoom gameRoom) {
        this.gameRoom = gameRoom;
    }

    public int getPlayerId() {
        return playerId;
    }

    public int getRoomId() {
        return roomId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public GameRoom getGameRoom() {
        return gameRoom;
    }
}
