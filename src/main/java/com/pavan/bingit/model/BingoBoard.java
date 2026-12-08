
package com.pavan.bingit.model;

import java.util.ArrayList;
import java.util.Collections;

public class BingoBoard {

    private final int[][] board = new int[5][5];
    private final boolean[][] marked = new boolean[5][5];

    public BingoBoard() {
        initializeBoard();
    }

    public BingoBoard(int[][] layout) {

        if (layout == null || layout.length != 5) {
            throw new IllegalArgumentException("Board must have 5 rows.");
        }

        boolean[] seen = new boolean[26];

        for (int i = 0; i < 5; i++) {

            if (layout[i] == null || layout[i].length != 5) {
                throw new IllegalArgumentException(
                        "Every row must contain 5 numbers."
                );
            }

            for (int j = 0; j < 5; j++) {

                int number = layout[i][j];

                if (number < 1 || number > 25 || seen[number]) {
                    throw new IllegalArgumentException(
                            "Board must contain every number from 1 to 25 exactly once."
                    );
                }

                seen[number] = true;
                board[i][j] = number;
            }
        }
    }

    private void initializeBoard() {

        ArrayList<Integer> numbers = new ArrayList<>();

        for (int i = 1; i <= 25; i++) {
            numbers.add(i);
        }

        Collections.shuffle(numbers);

        int index = 0;

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                board[i][j] = numbers.get(index++);
            }
        }
    }

    public void markNumber(int number) {

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {

                if (board[i][j] == number) {
                    marked[i][j] = true;
                    return;
                }
            }
        }
    }

    public int countCompletedLines() {

        int count = 0;

        // Rows
        for (int i = 0; i < 5; i++) {

            boolean complete = true;

            for (int j = 0; j < 5; j++) {
                if (!marked[i][j]) {
                    complete = false;
                    break;
                }
            }

            if (complete) count++;
        }

        // Columns
        for (int j = 0; j < 5; j++) {

            boolean complete = true;

            for (int i = 0; i < 5; i++) {
                if (!marked[i][j]) {
                    complete = false;
                    break;
                }
            }

            if (complete) count++;
        }

        // Main diagonal
        boolean mainDiagonal = true;

        for (int i = 0; i < 5; i++) {
            if (!marked[i][i]) {
                mainDiagonal = false;
                break;
            }
        }

        if (mainDiagonal) count++;

        // Opposite diagonal
        boolean oppositeDiagonal = true;

        for (int i = 0; i < 5; i++) {
            if (!marked[i][4 - i]) {
                oppositeDiagonal = false;
                break;
            }
        }

        if (oppositeDiagonal) count++;

        return count;
    }

    public void displayBoard() {

        for (int i = 0; i < 5; i++) {

            for (int j = 0; j < 5; j++) {

                if (marked[i][j]) {
                    System.out.printf("[%2d] ", board[i][j]);
                } else {
                    System.out.printf(" %2d  ", board[i][j]);
                }
            }

            System.out.println();
        }
    }

    public String toNetworkString() {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < 5; i++) {

            for (int j = 0; j < 5; j++) {

                if (marked[i][j]) {
                    result.append("*");
                }

                result.append(board[i][j]);

                if (j < 4) {
                    result.append(",");
                }
            }

            if (i < 4) {
                result.append(";");
            }
        }

        return result.toString();
    }
}
