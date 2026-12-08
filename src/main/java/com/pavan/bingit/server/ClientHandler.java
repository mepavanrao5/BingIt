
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

            // Read the initial registration message
            String joinMessage = input.readLine();

            if (joinMessage == null) {
                sendMessage("ERROR|Invalid registration request.");
                return;
            }

            String[] registrationParts = joinMessage.split("\\|", -1);

            if (registrationParts.length != 2 ||
                    !registrationParts[0].equals("JOIN")) {

                sendMessage("ERROR|Invalid registration request.");
                return;
            }

            String name = registrationParts[1].trim();

            if (!name.matches("[a-zA-Z0-9 ]{1,20}")) {

                sendMessage(
                        "ERROR|Name must contain 1 to 20 characters "
                                + "and only letters, numbers, or spaces."
                );

                return;
            }

            playerName = name;

            // Register player without automatic matchmaking
            roomManager.registerPlayer(this, playerName);

            String message;

            // Handle commands from this client
            while ((message = input.readLine()) != null) {

                if (message.equalsIgnoreCase("QUIT")) {
                    break;
                }

                String[] parts = message.split("\\|", -1);

                // Create a private room
                if (parts.length == 1 &&
                        parts[0].equals("CREATE_ROOM")) {

                    roomManager.createRoom(this);
                }

                // Join an existing private room
                else if (parts.length == 2 &&
                        parts[0].equals("JOIN_ROOM")) {

                    try {

                        int requestedRoomId =
                                Integer.parseInt(parts[1].trim());

                        if (requestedRoomId <= 0) {
                            sendMessage("ERROR|Invalid room ID.");
                        } else {
                            roomManager.joinRoom(this, requestedRoomId);
                        }

                    } catch (NumberFormatException e) {

                        sendMessage("ERROR|Invalid room ID format.");
                    }
                }

                // Call a Bingo number
                else if (parts.length == 2 &&
                        parts[0].equals("CALL")) {

                    try {

                        int number = Integer.parseInt(parts[1].trim());

                        if (gameRoom == null) {
                            sendMessage(
                                    "ERROR|You are not in an active game room."
                            );
                        } else {
                            gameRoom.callNumber(this, number);
                        }

                    } catch (NumberFormatException e) {

                        sendMessage("ERROR|Invalid number format.");
                    }
                }

                // Reject unknown or malformed commands
                else {

                    sendMessage("ERROR|Invalid command format.");
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "Connection error: " + e.getMessage()
            );

        } finally {

            // Remove this player if they created a room
            // but nobody joined it yet.
            roomManager.removeWaitingPlayer(this);

            // Notify the opponent if a game was active.
            GameRoom currentRoom = gameRoom;

            if (currentRoom != null) {
                currentRoom.playerDisconnected(this);
            }

            System.out.println(
                    (playerName != null ? playerName : "Unknown player")
                            + " disconnected."
            );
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
