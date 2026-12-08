
package com.pavan.bingit;

import com.pavan.bingit.model.Player;
import com.pavan.bingit.service.GameManager;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("========================");
        System.out.println("         BINGIT");
        System.out.println("========================");

        Player player1 = new Player(1, "Pavan");
        Player player2 = new Player(2, "Player 2");

        GameManager game = new GameManager(player1, player2);

        System.out.println("\nGame started!");

        while (!game.isGameOver()) {

            Player currentPlayer = game.getCurrentPlayer();

            System.out.println("\n========================");
            System.out.println(currentPlayer.getPlayerName() + "'s TURN");
            System.out.println("========================");

            System.out.println("\nYour Bingo Board:");
            currentPlayer.getBingoBoard().displayBoard();

            System.out.println("\nScoreboard:");
            System.out.println(player1.getPlayerName() + ": "
                    + game.getPlayer1Lines() + "/5");

            System.out.println(player2.getPlayerName() + ": "
                    + game.getPlayer2Lines() + "/5");

            System.out.println("\nCalled numbers: "
                    + game.getCalledNumbers());

            System.out.print("\nEnter a number (1-25): ");

            if (!scanner.hasNextInt()) {
                System.out.println("Please enter a valid integer.");
                scanner.next();
                continue;
            }

            int number = scanner.nextInt();

            game.callNumber(number);

            if (!game.isGameOver()) {
                System.out.println("\nPass the device to the next player.");
                System.out.println("Press Enter when ready...");

                scanner.nextLine();
                scanner.nextLine();
            }
        }

        System.out.println("\n========== FINAL RESULT ==========");
        System.out.println("Winner: " + game.getResult());
        System.out.println(player1.getPlayerName() + ": "
                + game.getPlayer1Lines() + "/5 lines");
        System.out.println(player2.getPlayerName() + ": "
                + game.getPlayer2Lines() + "/5 lines");
        System.out.println("==================================");

        scanner.close();
    }
}
