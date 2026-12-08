
package com.pavan.bingit.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BingoBoardTest {

    @Test
    void newBoardShouldHaveZeroCompletedLines() {

        BingoBoard board = new BingoBoard();

        assertEquals(0, board.countCompletedLines());
    }

    @Test
    void markingAllNumbersShouldCompleteTwelveLines() {

        BingoBoard board = new BingoBoard();

        for (int number = 1; number <= 25; number++) {
            board.markNumber(number);
        }

        assertEquals(12, board.countCompletedLines());
    }

    @Test
    void markingSameNumberAgainShouldNotIncreaseLineCount() {

        BingoBoard board = new BingoBoard();

        for (int number = 1; number <= 25; number++) {
            board.markNumber(number);
        }

        int initialCount = board.countCompletedLines();

        board.markNumber(10);
        board.markNumber(10);

        assertEquals(initialCount, board.countCompletedLines());
    }
}
