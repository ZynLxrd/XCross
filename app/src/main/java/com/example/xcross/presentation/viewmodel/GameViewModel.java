package com.example.xcross.presentation.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.xcross.domain.GameState;
import com.example.xcross.domain.model.Cell;

/**
 * ViewModel для игры "Крестики-нолики".
 *
 * <p>
 * Хранит состояние игры, управляет ходами,
 * счётом партий и сообщает UI об изменениях
 * через LiveData.
 * </p>
 *
 * <p>
 * Не содержит ссылок на Activity / Context.
 * </p>
 */
public class GameViewModel extends ViewModel {

    /**
     * Состояние игры
     */
    private final GameState gameState = new GameState();

    /**
     * Игровое поле
     */
    private final MutableLiveData<Cell[]> boardLiveData = new MutableLiveData<>();

    /**
     * Чей сейчас ход (true — X, false — O)
     */
    private final MutableLiveData<Boolean> xTurnLiveData = new MutableLiveData<>();

    /**
     * Выигрышная линия (3 индекса)
     */
    private final MutableLiveData<int[]> winningLineLiveData = new MutableLiveData<>();

    /**
     * Флаг окончания текущей партии
     */
    private boolean gameFinished = false;

    /**
     * Счёт партий
     */
    private int xScore = 0;
    private int oScore = 0;
    private int draws = 0;

    /**
     * Создаёт ViewModel и инициализирует состояние.
     */
    public GameViewModel() {
        publishState();
    }

    /* ===================== LiveData ===================== */

    /**
     * @return LiveData игрового поля
     */
    public LiveData<Cell[]> getBoard() {
        return boardLiveData;
    }

    /**
     * @return LiveData текущего хода
     */
    public LiveData<Boolean> isXTurn() {
        return xTurnLiveData;
    }

    /**
     * @return LiveData выигрышной линии
     */
    public LiveData<int[]> getWinningLine() {
        return winningLineLiveData;
    }

    /**
     * @return текущее состояние игры
     */
    public GameState getGameState() {
        return gameState;
    }

    /* ===================== Логика игры ===================== */

    /**
     * Делает ход в указанную клетку.
     *
     * @param index индекс клетки (0–8)
     */
    public void makeMove(int index) {
        if (gameFinished) {
            return;
        }

        boolean success = gameState.makeMove(index);
        if (!success) {
            return;
        }

        publishState();
        checkGameResult();
    }


    /**
     * Проверяет состояние игры:
     * победа X, победа O или ничья.
     */
    private void checkGameResult() {
        if (gameState.checkWin(Cell.X)) {
            xScore++;
            gameFinished = true;
            winningLineLiveData.setValue(gameState.getWinningLine(Cell.X));
        } else if (gameState.checkWin(Cell.O)) {
            oScore++;
            gameFinished = true;
            winningLineLiveData.setValue(gameState.getWinningLine(Cell.O));
        } else if (gameState.isFull()) {
            draws++;
            gameFinished = true;
            winningLineLiveData.setValue(null);
        } else {
            winningLineLiveData.setValue(null);
        }
    }

    /**
     * Сбрасывает текущую партию.
     * Счёт сохраняется.
     */
    public void resetGame() {
        gameState.reset();
        gameFinished = false;
        publishState();
        winningLineLiveData.setValue(null);
    }

    /**
     * Обновляет LiveData текущего состояния.
     */
    private void publishState() {
        boardLiveData.setValue(gameState.getBoardCopy());
        xTurnLiveData.setValue(gameState.isXTurn());
    }

    /* ===================== Счёт ===================== */

    /**
     * @return количество побед X
     */
    public int getXScore() {
        return xScore;
    }

    /**
     * @return количество побед O
     */
    public int getOScore() {
        return oScore;
    }

    /**
     * @return количество ничьих
     */
    public int getDraws() {
        return draws;
    }
}
