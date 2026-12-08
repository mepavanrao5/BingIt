package com.pavan.bingit.server;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicInteger;

public class RoomManager {

    private final Queue<ClientHandler> waitingPlayers =
            new ArrayDeque<>();

    private final Map<Integer, GameRoom> activeRooms =
            new HashMap<>();

    private final AtomicInteger playerCounter = new AtomicInteger(0);
    private final AtomicInteger roomCounter = new AtomicInteger(0);

    public synchronized void registerPlayer(
            ClientHandler player,
            String playerName) {

        int playerId = playerCounter.incrementAndGet();

        player.setPlayerDetails(playerId, playerName);

        System.out.println(
                playerName + " registered with ID: " + playerId
        );

        if (waitingPlayers.isEmpty()) {

            waitingPlayers.add(player);

            player.sendMessage(
                    "WAITING|Waiting for another player..."
            );

            System.out.println(playerName + " is waiting.");

        } else {

            ClientHandler opponent = waitingPlayers.remove();

            int roomId = roomCounter.incrementAndGet();

            GameRoom room = new GameRoom(
                    roomId,
                    opponent,
                    player,
                    this
            );

            activeRooms.put(roomId, room);

            opponent.setRoomId(roomId);
            player.setRoomId(roomId);

            opponent.assignRoom(room);
            player.assignRoom(room);

            opponent.sendMessage(
                    "MATCHED|" + roomId + "|"
                            + opponent.getPlayerId() + "|"
                            + player.getPlayerName()
            );

            player.sendMessage(
                    "MATCHED|" + roomId + "|"
                            + player.getPlayerId() + "|"
                            + opponent.getPlayerName()
            );

            opponent.sendMessage(
                    "BOARD|" + room.getBoardForPlayer(
                            opponent.getPlayerId()
                    )
            );

            player.sendMessage(
                    "BOARD|" + room.getBoardForPlayer(
                            player.getPlayerId()
                    )
            );

            System.out.println(
                    "Room " + roomId + " created: "
                            + opponent.getPlayerName() + " vs "
                            + player.getPlayerName()
            );
        }
    }

    public synchronized void removeWaitingPlayer(
            ClientHandler player) {

        waitingPlayers.remove(player);
    }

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