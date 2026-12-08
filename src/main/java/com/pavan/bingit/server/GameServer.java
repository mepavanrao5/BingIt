
package com.pavan.bingit.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GameServer {

    public static void main(String[] args) {

        ExecutorService threadPool =
                Executors.newFixedThreadPool(10);

        RoomManager roomManager = new RoomManager();

        try (ServerSocket serverSocket = new ServerSocket(5000)) {

            System.out.println("BingIt server started!");
            System.out.println("Waiting for players...");

            while (true) {

                Socket clientSocket = serverSocket.accept();

                System.out.println("New connection received.");

                ClientHandler handler =
                        new ClientHandler(clientSocket, roomManager);

                threadPool.execute(handler);
            }

        } catch (IOException e) {

            System.out.println(
                    "Server error: " + e.getMessage()
            );

        } finally {

            threadPool.shutdown();
        }
    }
}
