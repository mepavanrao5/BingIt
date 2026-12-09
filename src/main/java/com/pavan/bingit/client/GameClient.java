
package com.pavan.bingit.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class GameClient {

    public static void main(String[] args) {

        try (
                Socket socket = new Socket("shortline.proxy.rlwy.net", 36574);

                BufferedReader serverInput = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );

                PrintWriter serverOutput = new PrintWriter(
                        socket.getOutputStream(), true
                );

                BufferedReader keyboard = new BufferedReader(
                        new InputStreamReader(System.in)
                )
        ) {

            System.out.println("========================");
            System.out.println("         BINGIT");
            System.out.println("========================");

            System.out.print("Enter your player name: ");

            String name = keyboard.readLine();

            if (name == null) {
                return;
            }

            serverOutput.println("JOIN|" + name);

            int playerId = -1;
            boolean matched = false;

            // Read the lobby menu and handle room creation/joining.
            while (!matched) {

                System.out.println("\n========== GAME LOBBY ==========");
                System.out.println("1. Create Room");
                System.out.println("2. Join Room");
                System.out.println("3. Exit");

                System.out.print("Choose an option: ");

                String choice = keyboard.readLine();

                if (choice == null || choice.equals("3")) {
                    serverOutput.println("QUIT");
                    return;
                }

                if (choice.equals("1")) {

                    serverOutput.println("CREATE_ROOM");

                } else if (choice.equals("2")) {

                    System.out.print("Enter Room ID: ");

                    String roomId = keyboard.readLine();

                    if (roomId == null) {
                        serverOutput.println("QUIT");
                        return;
                    }

                    serverOutput.println("JOIN_ROOM|" + roomId.trim());

                } else {

                    System.out.println("Invalid choice. Try again.");
                    continue;
                }

                // Wait for the server's response.
                String response;

                while ((response = serverInput.readLine()) != null) {

                    String[] parts = response.split("\\|", 4);

                    if (parts[0].equals("ROOM_CREATED")) {

                        if (parts.length == 2) {

                            System.out.println("\n========================");
                            System.out.println("      ROOM CREATED");
                            System.out.println("========================");
                            System.out.println("Room ID: " + parts[1]);
                            System.out.println(
                                    "Share this ID with your opponent."
                            );
                            System.out.println(
                                    "Waiting for the second player..."
                            );
                        }

                    } else if (parts[0].equals("MATCHED")) {

                        if (parts.length != 4) {
                            System.out.println(
                                    "Invalid response received from server."
                            );
                            return;
                        }

                        int roomId = Integer.parseInt(parts[1]);
                        playerId = Integer.parseInt(parts[2]);
                        String opponentName = parts[3];

                        System.out.println("\n========================");
                        System.out.println("       MATCH FOUND");
                        System.out.println("========================");
                        System.out.println("Room ID: " + roomId);
                        System.out.println("Your Player ID: " + playerId);
                        System.out.println("Opponent: " + opponentName);

                        String boardMessage = serverInput.readLine();

                        if (boardMessage == null ||
                                !boardMessage.startsWith("BOARD|")) {

                            System.out.println(
                                    "Could not receive your Bingo board."
                            );
                            return;
                        }

                        displayBoard(boardMessage.substring(6));

                        matched = true;
                        break;

                    } else if (parts[0].equals("ERROR")) {

                        System.out.println(
                                "\nServer: " +
                                        (parts.length > 1 ? parts[1] : "Unknown error")
                        );

                        break;

                    } else {

                        System.out.println(
                                "Unexpected server response: " + response
                        );
                    }
                }

                if (response == null) {
                    System.out.println("Server connection closed.");
                    return;
                }
            }

            final int myPlayerId = playerId;

            AtomicBoolean gameOver = new AtomicBoolean(false);

            // Queue for keyboard input.
            BlockingQueue<String> inputQueue =
                    new LinkedBlockingQueue<>();

            // Dedicated keyboard reader thread.
            Thread keyboardReader = new Thread(() -> {

                try {

                    String line;

                    while ((line = keyboard.readLine()) != null) {
                        inputQueue.put(line);
                    }

                    inputQueue.put("exit");

                } catch (IOException | InterruptedException e) {

                    Thread.currentThread().interrupt();
                }
            });

            keyboardReader.setDaemon(true);
            keyboardReader.start();

            // Dedicated server listener thread.
            Thread listener = new Thread(() -> {

                try {

                    String serverMessage;

                    while ((serverMessage = serverInput.readLine()) != null) {

                        String[] data = serverMessage.split("\\|", 8);

                        if (data[0].equals("UPDATE") && data.length == 8) {

                            int number = Integer.parseInt(data[1]);

                            int player1Lines = Integer.parseInt(data[2]);
                            int player2Lines = Integer.parseInt(data[3]);

                            int nextPlayerId = Integer.parseInt(data[4]);

                            boolean finished =
                                    Boolean.parseBoolean(data[5]);

                            String result = data[6];
                            String boardData = data[7];

                            System.out.println(
                                    "\n\n========== GAME UPDATE =========="
                            );

                            System.out.println("Number called: " + number);
                            System.out.println(
                                    "Player 1: " + player1Lines + "/5 lines"
                            );
                            System.out.println(
                                    "Player 2: " + player2Lines + "/5 lines"
                            );

                            System.out.println("\nYour updated board:");

                            displayBoard(boardData);

                            if (finished) {

                                gameOver.set(true);

                                System.out.println(
                                        "\n========== GAME OVER =========="
                                );

                                System.out.println(result);
                                System.out.println(
                                        "==============================="
                                );

                            } else if (nextPlayerId == myPlayerId) {

                                System.out.println("\nIt's your turn!");

                            } else {

                                System.out.println(
                                        "\nWaiting for opponent's turn..."
                                );
                            }

                        } else if (data[0].equals("ERROR")) {

                            System.out.println(
                                    "\nServer: " + data[1]
                            );

                        } else if (data[0].equals("DISCONNECTED")) {

                            gameOver.set(true);

                            System.out.println(
                                    "\n========== OPPONENT LEFT =========="
                            );

                            System.out.println(data[1]);

                            System.out.println(
                                    "=================================="
                            );
                        }
                    }

                    if (!gameOver.get()) {

                        gameOver.set(true);

                        System.out.println(
                                "\nServer connection closed."
                        );
                    }

                } catch (IOException e) {

                    if (!gameOver.get()) {

                        gameOver.set(true);

                        System.out.println(
                                "\nLost connection to server."
                        );
                    }
                }
            });

            listener.setDaemon(true);
            listener.start();

            System.out.println("\nGame started!");
            System.out.println(
                    "Enter a number between 1 and 25 to call it."
            );
            System.out.println("Type exit to disconnect.");

            // Main game input loop.
            while (!gameOver.get()) {

                System.out.print("\nCall number: ");
                System.out.flush();

                String message = null;

                while (message == null && !gameOver.get()) {

                    message = inputQueue.poll(
                            200,
                            TimeUnit.MILLISECONDS
                    );
                }

                if (gameOver.get()) {
                    break;
                }

                if (message == null) {
                    continue;
                }

                if (message.equalsIgnoreCase("exit")) {

                    serverOutput.println("QUIT");
                    break;
                }

                try {

                    int number = Integer.parseInt(message.trim());

                    serverOutput.println("CALL|" + number);

                } catch (NumberFormatException e) {

                    System.out.println(
                            "Please enter a valid integer."
                    );
                }
            }

            if (gameOver.get()) {

                System.out.println(
                        "\nGame finished. No more moves allowed."
                );
            }

        } catch (IOException e) {

            System.out.println(
                    "Connection error: " + e.getMessage()
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println("Client interrupted.");
        }
    }

    private static void displayBoard(String boardData) {

        System.out.println("\n========== YOUR BOARD ==========");

        String[] rows = boardData.split(";");

        for (String row : rows) {

            String[] numbers = row.split(",");

            for (String number : numbers) {

                if (number.startsWith("*")) {

                    System.out.printf(
                            "[%2s] ",
                            number.substring(1)
                    );

                } else {

                    System.out.printf(" %2s  ", number);
                }
            }

            System.out.println();
        }

        System.out.println("================================");
    }
}
