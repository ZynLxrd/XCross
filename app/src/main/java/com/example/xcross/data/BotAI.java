package com.example.xcross.data;

import com.example.xcross.domain.GameState;
import com.example.xcross.domain.model.Cell;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Класс BotAI отвечает за выбор хода компьютера (бота) для разных уровней сложности.
 */
public class BotAI {

    private static final int BOARD_SIZE = 9;

    private final GameState gameState;
    private final Random random;

    /**
     * Конструктор класса BotAI.
     *
     * @param gameState объект состояния игры, используемый для анализа текущего положения на поле
     */
    public BotAI(GameState gameState) {
        this.gameState = gameState;
        this.random = new Random();
    }

    /**
     * Выбор случайного хода для легкого уровня.
     *
     * @return индекс клетки для хода
     */
    public int easyMove() {
        return randomMove();
    }

    /**
     * Выбор хода для среднего уровня.
     * Сначала пытается выиграть, затем блокирует игрока, иначе случайный ход.
     *
     * @return индекс клетки для хода
     */
    public int mediumMove() {
        Integer winningMove = findWinningMove(Cell.O);
        if (winningMove != null) return winningMove;

        Integer blockingMove = findWinningMove(Cell.X);
        if (blockingMove != null) return blockingMove;

        return randomMove();
    }

    /**
     * Выбор хода для сложного уровня.
     * Сначала пытается выиграть, затем блокирует игрока, иначе использует стратегию среднего уровня.
     *
     * @return индекс клетки для хода
     */
    public int hardMove() {
        Integer winningMove = findWinningMove(Cell.O);
        if (winningMove != null) return winningMove;

        Integer blockingMove = findWinningMove(Cell.X);
        if (blockingMove != null) return blockingMove;

        return mediumMove();
    }

    /**
     * Выбор хода для невозможного уровня.
     * Использует алгоритм minimax для оптимального хода.
     *
     * @return индекс клетки для хода
     */
    public int impossibleMove() {
        return findBestMove();
    }

    /**
     * Поиск выигрышного хода для указанного игрока.
     *
     * @param player игрок (Cell.X или Cell.O)
     * @return индекс клетки для выигрыша, или null если такого хода нет
     */
    private Integer findWinningMove(Cell player) {
        for (int i = 0; i < BOARD_SIZE; i++) {
            if (gameState.getCell(i) == Cell.EMPTY) {
                gameState.setCell(i, player);
                boolean isWin = gameState.checkWin(player);
                gameState.setCell(i, Cell.EMPTY);
                if (isWin) return i;
            }
        }
        return null;
    }

    /**
     * Выбор случайного хода из свободных клеток.
     *
     * @return индекс случайной пустой клетки, или -1 если ход невозможен
     */
    private int randomMove() {
        List<Integer> freeCells = new ArrayList<>();
        for (int i = 0; i < BOARD_SIZE; i++) {
            if (gameState.getCell(i) == Cell.EMPTY) freeCells.add(i);
        }
        if (freeCells.isEmpty()) return -1;
        return freeCells.get(random.nextInt(freeCells.size()));
    }

    /**
     * Находит оптимальный ход с использованием алгоритма minimax.
     *
     * @return индекс клетки для оптимального хода
     */
    private int findBestMove() {
        int bestScore = Integer.MIN_VALUE;
        int bestMove = -1;

        for (int i = 0; i < BOARD_SIZE; i++) {
            if (gameState.getCell(i) == Cell.EMPTY) {
                gameState.setCell(i, Cell.O);
                int score = minimax(false, 0);
                gameState.setCell(i, Cell.EMPTY);

                if (score > bestScore) {
                    bestScore = score;
                    bestMove = i;
                }
            }
        }
        return bestMove;
    }

    /**
     * Алгоритм minimax для оценки позиций на доске.
     *
     * @param isMax true, если ход текущего игрока максимизирует оценку
     * @param depth глубина рекурсии
     * @return оценка хода
     */
    private int minimax(boolean isMax, int depth) {
        if (gameState.checkWin(Cell.O)) return 10 - depth;
        if (gameState.checkWin(Cell.X)) return depth - 10;
        if (gameState.isFull()) return 0;

        int bestScore = isMax ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (int i = 0; i < BOARD_SIZE; i++) {
            if (gameState.getCell(i) == Cell.EMPTY) {
                gameState.setCell(i, isMax ? Cell.O : Cell.X);
                int score = minimax(!isMax, depth + 1);
                gameState.setCell(i, Cell.EMPTY);

                bestScore = isMax ? Math.max(bestScore, score) : Math.min(bestScore, score);
            }
        }

        return bestScore;
    }
}
