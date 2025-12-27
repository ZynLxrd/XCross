package com.example.xcross.domain;

import com.example.xcross.domain.model.Cell;

import java.util.Arrays;

/**
 * Класс, представляющий состояние игры "Крестики-нолики".
 *
 * <p>
 * Хранит игровое поле, текущий ход и предоставляет
 * методы для проверки победы, ничьей и выполнения ходов.
 * </p>
 *
 * <p>
 * Класс НЕ содержит UI-логики и может безопасно
 * использоваться ботом и use case'ами.
 * </p>
 */
public class GameState {

    /**
     * Размер игрового поля (3x3)
     */
    public static final int BOARD_SIZE = 9;

    /**
     * Все возможные выигрышные комбинации
     */
    private static final int[][] WIN_LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
    };

    /**
     * Игровое поле
     */
    private final Cell[] board = new Cell[BOARD_SIZE];

    /**
     * true — ход крестиков, false — ход ноликов
     */
    private boolean xTurn = true;

    /**
     * Создаёт новое состояние игры.
     * Поле очищается, первый ход — за X.
     */
    public GameState() {
        reset();
    }

    /**
     * Выполняет ход текущего игрока в указанную клетку.
     *
     * @param index индекс клетки (0–8)
     * @return true, если ход выполнен успешно
     */
    public boolean makeMove(int index) {
        if (!canMakeMove(index)) {
            return false;
        }

        board[index] = getCurrentPlayer();
        xTurn = !xTurn;
        return true;
    }

    /**
     * Проверяет, можно ли сделать ход в клетку.
     *
     * @param index индекс клетки
     * @return true, если ход возможен
     */
    public boolean canMakeMove(int index) {
        return index >= 0 && index < BOARD_SIZE && board[index] == Cell.EMPTY;
    }

    /**
     * Возвращает текущего игрока.
     *
     * @return Cell.X или Cell.O
     */
    public Cell getCurrentPlayer() {
        return xTurn ? Cell.X : Cell.O;
    }

    /**
     * Принудительно устанавливает значение клетки.
     * Используется ботом (minimax).
     *
     * @param index индекс клетки
     * @param cell  значение клетки
     */
    public void setCell(int index, Cell cell) {
        board[index] = cell;
    }

    /**
     * Возвращает значение клетки.
     *
     * @param index индекс клетки
     * @return значение клетки
     */
    public Cell getCell(int index) {
        return board[index];
    }

    /**
     * Проверяет, чей сейчас ход.
     *
     * @return true — X, false — O
     */
    public boolean isXTurn() {
        return xTurn;
    }

    /**
     * Проверяет, заполнено ли поле полностью.
     *
     * @return true, если ходов больше нет
     */
    public boolean isFull() {
        for (Cell cell : board) {
            if (cell == Cell.EMPTY) {
                return false;
            }
        }
        return true;
    }

    /**
     * Проверяет победу указанного игрока.
     *
     * @param player игрок (X или O)
     * @return true, если игрок победил
     */
    public boolean checkWin(Cell player) {
        for (int[] line : WIN_LINES) {
            if (board[line[0]] == player &&
                    board[line[1]] == player &&
                    board[line[2]] == player) {
                return true;
            }
        }
        return false;
    }

    /**
     * Возвращает выигрышную линию игрока.
     *
     * @param player игрок
     * @return массив из 3 индексов или null
     */
    public int[] getWinningLine(Cell player) {
        for (int[] line : WIN_LINES) {
            if (board[line[0]] == player &&
                    board[line[1]] == player &&
                    board[line[2]] == player) {
                return line.clone();
            }
        }
        return null;
    }

    /**
     * Возвращает копию игрового поля.
     *
     * @return копия массива клеток
     */
    public Cell[] getBoardCopy() {
        return board.clone();
    }

    /**
     * Сбрасывает состояние игры.
     * Поле очищается, первый ход — X.
     */
    public void reset() {
        Arrays.fill(board, Cell.EMPTY);
        xTurn = true;
    }
}
