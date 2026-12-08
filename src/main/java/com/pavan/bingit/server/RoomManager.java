
package com.pavan.bingit.server;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class RoomManager {

    // Rooms waiting for their second player
    private final Map<Integer, ClientHandler> pendingRooms =
            new HashMap<>();

    // Rooms where both players have joined
    private final Map<Integer, GameRoom> activeRooms =
            new HashMap<>();

    private final AtomicInteger playerCounter =
            new AtomicInteger(0);

    private final AtomicInteger roomCounter =
            new AtomicInteger(1000);

    // Register a newly connected player
    public synchronized void registerPlayer(
            ClientHandler player,
            String playerName) {

        int playerId = playerCounter.incrementAndGet();

        player.setPlayerDetails(playerId, playerName);

        System.out.println(
                playerName + " registered with ID: " + playerId
        );
    }

    // Create a private room
    public synchronized void createRoom(ClientHandler player) {

        if (player.getRoomId() != 0) {
            player.sendMessage("ERROR|You are already in a room.");
            return;
        }

        int roomId = roomCounter.incrementAndGet();

        pendingRooms.put(roomId, player);

        player.setRoomId(roomId);

        player.sendMessage("ROOM_CREATED|" + roomId);

        System.out.println(
                "Room " + roomId + " created by "
                        + player.getPlayerName()
        );
    }

    // Join an existing private room
    public synchronized void joinRoom(
            ClientHandler player,
            int roomId) {

        if (player.getRoomId() != 0) {
            player.sendMessage("ERROR|You are already in a room.");
            return;
        }

        ClientHandler creator = pendingRooms.get(roomId);

        if (creator == null) {
            player.sendMessage("ERROR|Room does not exist.");
            return;
        }

        if (creator == player) {
            player.sendMessage(
                    "ERROR|You cannot join your own room."
            );
            return;
        }

        // Create the actual game room
        GameRoom room = new GameRoom(
                roomId,
                creator,
                player,
                this
        );

        // Move the room from pending to active
        pendingRooms.remove(roomId);
        activeRooms.put(roomId, room);

        creator.setRoomId(roomId);
        player.setRoomId(roomId);

        creator.assignRoom(room);
        player.assignRoom(room);

        // Notify both players
        creator.sendMessage(
                "MATCHED|" + roomId + "|"
                        + creator.getPlayerId() + "|"
                        + player.getPlayerName()
        );

        player.sendMessage(
                "MATCHED|" + roomId + "|"
                        + player.getPlayerId() + "|"
                        + creator.getPlayerName()
        );

        // Send individual boards
        creator.sendMessage(
                "BOARD|" + room.getBoardForPlayer(
                        creator.getPlayerId()
                )
        );

        player.sendMessage(
                "BOARD|" + room.getBoardForPlayer(
                        player.getPlayerId()
                )
        );

        System.out.println(
                "Room " + roomId + " started: "
                        + creator.getPlayerName() + " vs "
                        + player.getPlayerName()
        );
    }

    // Remove a room if its creator disconnects before anyone joins
    public synchronized void removeWaitingPlayer(
            ClientHandler player) {

        pendingRooms.entrySet().removeIf(
                entry -> entry.getValue() == player
        );
    }

    // Remove a completed or abandoned active room
    public synchronized void removeRoom(
            int roomId,
            GameRoom room) {

        boolean removed = activeRooms.remove(roomId, room);

        if (removed) {
            System.out.println(
                    "Room " + roomId + " removed from active rooms."
            );
        }
    }
}
