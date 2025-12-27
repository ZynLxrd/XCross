package com.example.xcross.presentation.view;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.xcross.R;
import com.example.xcross.data.BotAI;
import com.example.xcross.data.BotDifficulty;
import com.example.xcross.domain.model.Cell;
import com.example.xcross.presentation.viewmodel.GameViewModel;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Экран игрового процесса «Крестики-нолики».
 *
 * <p>
 * Поддерживает:
 * <ul>
 *     <li>Одиночную игру против бота (4 сложности)</li>
 *     <li>Игру с другом на одном устройстве</li>
 *     <li>Подсветку победной линии</li>
 *     <li>Анимации ходов</li>
 *     <li>Подсчёт очков и ничьих</li>
 * </ul>
 */
public class XCrossGameActivity extends AppCompatActivity {

    /**
     * UI
     */
    private TextView gameModeTV;
    private TextView turnTV;
    private TextView scoreTV;
    private Button resetBtn;
    private Button menuBtn;
    private List<Button> cells;

    /**
     * Режимы игры
     */
    private boolean soloMode;
    private BotDifficulty difficulty;

    /**
     * Игровые символы
     */
    private Cell playerCell;
    private Cell botCell;

    /**
     * Логика
     */
    private GameViewModel viewModel;
    private BotAI botAI;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_xcross_game);

        initViews();
        initViewModel();
        initGameMode();
        initBoard();
        initObservers();

        resetBtn.setOnClickListener(v -> resetGame());
        menuBtn.setOnClickListener(v -> finish());

        // Если бот играет за X — он ходит первым
        if (soloMode && botCell == Cell.X) {
            botMove();
        }
    }

    /**
     * Инициализация View-компонентов.
     */
    private void initViews() {
        gameModeTV = findViewById(R.id.gameModeTV);
        turnTV = findViewById(R.id.turnTV);
        scoreTV = findViewById(R.id.scoreTV);
        resetBtn = findViewById(R.id.resetGameButton);
        menuBtn = findViewById(R.id.backToMenuButton);
    }

    /**
     * Инициализация ViewModel.
     */
    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(GameViewModel.class);
    }

    /**
     * Определение режима игры и начальных параметров.
     */
    @SuppressLint("SetTextI18n")
    private void initGameMode() {
        soloMode = getIntent().getBooleanExtra("gameMode", false);

        if (soloMode) {
            difficulty = BotDifficulty.valueOf(getIntent().getStringExtra("botDifficulty"));
            String playerSymbol = getIntent().getStringExtra("playerSymbol");

            playerCell = "X".equals(playerSymbol) ? Cell.X : Cell.O;
            botCell = playerCell == Cell.X ? Cell.O : Cell.X;

            botAI = new BotAI(viewModel.getGameState());

            gameModeTV.setText("Одиночная: " + difficulty);
        } else {
            playerCell = Cell.X;
            gameModeTV.setText("Игра с другом");
        }

        updateTurnText();
    }

    /**
     * Инициализация игрового поля.
     */
    private void initBoard() {
        cells = Arrays.asList(
                findViewById(R.id.button1),
                findViewById(R.id.button2),
                findViewById(R.id.button3),
                findViewById(R.id.button4),
                findViewById(R.id.button5),
                findViewById(R.id.button6),
                findViewById(R.id.button7),
                findViewById(R.id.button8),
                findViewById(R.id.button9)
        );

        for (int i = 0; i < cells.size(); i++) {
            final int index = i;
            cells.get(i).setOnClickListener(v -> onCellClick(index));
        }
    }

    /**
     * Подписка на изменения ViewModel.
     */
    private void initObservers() {
        viewModel.getBoard().observe(this, board -> {
            updateBoard(board);
            updateScoreText();
        });

        viewModel.getWinningLine().observe(this, this::highlightWinningLine);

        viewModel.isXTurn().observe(this, xTurn -> updateTurnText());
    }

    /**
     * Обработка нажатия на клетку.
     */
    private void onCellClick(int index) {
        if (Objects.requireNonNull(viewModel.getBoard().getValue())[index] != Cell.EMPTY) return;

        if (soloMode) {
            if (isPlayerTurn()) {
                makeMove(index);
                if (!checkGameEnd()) botMove();
            }
        } else {
            makeMove(index);
            checkGameEnd();
        }
    }

    /**
     * Проверяет, сейчас ли ход игрока.
     */
    private boolean isPlayerTurn() {
        Boolean xTurn = viewModel.isXTurn().getValue();
        if (xTurn == null) return false;

        return (playerCell == Cell.X && xTurn) ||
                (playerCell == Cell.O && !xTurn);
    }

    /**
     * Выполнение хода игрока.
     */
    private void makeMove(int index) {
        viewModel.makeMove(index);
        animateButton(cells.get(index));
    }

    /**
     * Ход бота.
     */
    private void botMove() {
        int move = switch (difficulty) {
            case EASY -> botAI.easyMove();
            case MEDIUM -> botAI.mediumMove();
            case HARD -> botAI.hardMove();
            case IMPOSSIBLE -> botAI.impossibleMove();
        };

        if (move != -1) {
            viewModel.makeMove(move);
            animateButton(cells.get(move));
            checkGameEnd();
        }
    }

    /**
     * Обновляет визуальное состояние поля.
     */
    private void updateBoard(Cell[] board) {
        for (int i = 0; i < board.length; i++) {
            cells.get(i).setText(board[i] == Cell.EMPTY ? "" : board[i].name());
        }
    }

    /**
     * Обновляет текст текущего хода.
     */
    private void updateTurnText() {
        Boolean xTurn = viewModel.isXTurn().getValue();
        if (xTurn == null) return;

        if (soloMode) {
            turnTV.setText(isPlayerTurn()
                    ? "Ваш ход: " + playerCell
                    : "Ход бота: " + botCell);
        } else {
            turnTV.setText(xTurn ? "Ход: X" : "Ход: O");
        }

        animateTurnText();
    }

    /**
     * Подсветка победной линии.
     */
    private void highlightWinningLine(int[] line) {
        if (line == null) return;

        for (int index : line) {
            Button b = cells.get(index);
            b.setBackgroundColor(getColor(R.color.win_highlight));
            animateButton(b);
        }
    }

    /**
     * Проверка окончания партии.
     */
    private boolean checkGameEnd() {
        if (viewModel.getWinningLine().getValue() != null) {
            Cell winner = Objects.requireNonNull(viewModel.getBoard().getValue())[viewModel.getWinningLine().getValue()[0]];
            turnTV.setText(winner == Cell.X ? "Победили крестики!" : "Победили нолики!");
            disableBoard();
            return true;
        }

        if (Arrays.stream(Objects.requireNonNull(viewModel.getBoard().getValue())).allMatch(c -> c != Cell.EMPTY)) {
            turnTV.setText("Ничья!");
            disableBoard();
            return true;
        }

        return false;
    }

    /**
     * Сброс игры.
     */
    private void resetGame() {
        viewModel.resetGame();

        for (Button b : cells) {
            b.setBackgroundResource(R.drawable.cell_bg);
            b.setClickable(true);
            b.setText("");
        }

        updateTurnText();

        // Бот ходит первым после сброса
        if (soloMode && botCell == Cell.X) {
            botMove();
        }
    }

    /**
     * Обновление счёта.
     */
    @SuppressLint("SetTextI18n")
    private void updateScoreText() {
        scoreTV.setText(
                "X " + viewModel.getXScore() +
                        " : " + viewModel.getOScore() +
                        " | Ничьи: " + viewModel.getDraws()
        );
    }

    /**
     * Блокировка поля после окончания игры.
     */
    private void disableBoard() {
        for (Button b : cells) {
            b.setClickable(false);
        }
    }

    /**
     * Анимация клетки.
     */
    private void animateButton(Button b) {
        ScaleAnimation anim = new ScaleAnimation(
                0f, 1f, 0f, 1f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );
        anim.setDuration(200);
        b.startAnimation(anim);
    }

    /**
     * Анимация текста хода.
     */
    private void animateTurnText() {
        AlphaAnimation anim = new AlphaAnimation(0f, 1f);
        anim.setDuration(300);
        turnTV.startAnimation(anim);
    }
}
