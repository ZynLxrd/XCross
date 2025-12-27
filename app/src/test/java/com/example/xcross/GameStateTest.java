package com.example.xcross;

import com.example.xcross.domain.GameState;
import com.example.xcross.domain.model.Cell;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class GameStateTest {

    private GameState gameState;

    @Before
    public void setUp() {
        gameState = new GameState();
    }

    @Test
    public void board_isEmpty_onStart() {
        for (int i = 0; i < 9; i++) {
            assertEquals(Cell.EMPTY, gameState.getCell(i));
        }
    }

    @Test
    public void firstMove_isX() {
        gameState.makeMove(0);
        assertEquals(Cell.X, gameState.getCell(0));
    }

    @Test
    public void turn_switches_afterMove() {
        gameState.makeMove(0);
        gameState.makeMove(1);

        assertEquals(Cell.X, gameState.getCell(0));
        assertEquals(Cell.O, gameState.getCell(1));
    }

    @Test
    public void cannot_move_to_occupied_cell() {
        assertTrue(gameState.makeMove(0));
        assertFalse(gameState.makeMove(0));
    }

    @Test
    public void detects_win_for_X() {
        gameState.setCell(0, Cell.X);
        gameState.setCell(1, Cell.X);
        gameState.setCell(2, Cell.X);

        assertTrue(gameState.checkWin(Cell.X));
    }

    @Test
    public void detects_draw() {
        Cell[] drawBoard = {
                Cell.X, Cell.O, Cell.X,
                Cell.X, Cell.O, Cell.O,
                Cell.O, Cell.X, Cell.X
        };

        for (int i = 0; i < 9; i++) {
            gameState.setCell(i, drawBoard[i]);
        }

        assertTrue(gameState.isFull());
        assertFalse(gameState.checkWin(Cell.X));
        assertFalse(gameState.checkWin(Cell.O));
    }

    @Test
    public void reset_clears_board_and_turn() {
        gameState.makeMove(0);
        gameState.reset();

        for (int i = 0; i < 9; i++) {
            assertEquals(Cell.EMPTY, gameState.getCell(i));
        }

        assertTrue(gameState.isXTurn());
    }
}
