
package com.pavan.bingit.model;

import java.util.ArrayList;
import java.util.Collections;

public class BingoBoard {

    private final int[][] board = new int[5][5];
    private final boolean[][] marked = new boolean[5][5];

    public BingoBoard() {
        initializeBoard();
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

        boolean mainDiagonal = true;

        for (int i = 0; i < 5; i++) {
            if (!marked[i][i]) {
                mainDiagonal = false;
                break;
            }
        }

        if (mainDiagonal) count++;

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
}
