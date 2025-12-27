package com.example.xcross;

import com.example.xcross.data.BotAI;
import com.example.xcross.domain.GameState;
import com.example.xcross.domain.model.Cell;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class BotAITest {

    private GameState gameState;
    private BotAI botAI;

    @Before
    public void setUp() {
        gameState = new GameState();
        botAI = new BotAI(gameState);
    }

    @Test
    public void easyMove_returns_valid_index() {
        int move = botAI.easyMove();
        assertTrue(move >= 0 && move < 9);
    }

    @Test
    public void bot_blocks_winning_move_on_medium() {
        gameState.setCell(0, Cell.X);
        gameState.setCell(1, Cell.X);
        gameState.setCell(2, Cell.EMPTY);

        int move = botAI.mediumMove();

        assertEquals(2, move);
    }

    @Test
    public void bot_wins_if_possible() {
        gameState.setCell(3, Cell.O);
        gameState.setCell(4, Cell.O);
        gameState.setCell(5, Cell.EMPTY);

        int move = botAI.hardMove();

        assertEquals(5, move);
    }

    @Test
    public void impossible_bot_never_returns_invalid_move() {
        int move = botAI.impossibleMove();
        assertTrue(move >= 0 && move < 9);
    }
}
