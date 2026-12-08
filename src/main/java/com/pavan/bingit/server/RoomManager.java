
package com.pavan.bingit.server;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicInteger;

public class RoomManager {

    private final Queue<ClientHandler> waitingPlayers =
            new ArrayDeque<>();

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
                    player
            );

            opponent.setRoomId(roomId);
            player.setRoomId(roomId);

            opponent.assignRoom(room);
            player.assignRoom(room);

            // Notify the first player
            opponent.sendMessage(
                    "MATCHED|" + roomId + "|"
                            + opponent.getPlayerId() + "|"
                            + player.getPlayerName()
            );

            // Notify the second player
            player.sendMessage(
                    "MATCHED|" + roomId + "|"
                            + player.getPlayerId() + "|"
                            + opponent.getPlayerName()
            );

            // Send each player their own board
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
}
