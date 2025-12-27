package com.example.xcross.presentation.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.xcross.R;
import com.example.xcross.data.BotDifficulty;

/**
 * Главный экран приложения.
 *
 * <p>
 * Позволяет выбрать режим игры:
 * <ul>
 *     <li>Одиночная игра с ботом (разные сложности)</li>
 *     <li>Игра с другом на одном устройстве</li>
 * </ul>
 *
 * <p>
 * В одиночном режиме дополнительно
 * предлагается выбрать символ (X или O).
 * </p>
 */
public class MainActivity extends AppCompatActivity {

    /**
     * Кнопки одиночной игры
     */
    private Button soloEasyBtn;
    private Button soloMediumBtn;
    private Button soloHardBtn;
    private Button soloImpossibleBtn;

    /**
     * Кнопка игры с другом
     */
    private Button duoGameBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        initListeners();
    }

    /**
     * Инициализация View-компонентов.
     */
    private void initViews() {
        soloEasyBtn = findViewById(R.id.soloEasyBtn);
        soloMediumBtn = findViewById(R.id.soloMediumBtn);
        soloHardBtn = findViewById(R.id.soloHardBtn);
        soloImpossibleBtn = findViewById(R.id.soloImpossibleBtn);
        duoGameBtn = findViewById(R.id.duoGameButton);
    }

    /**
     * Назначение обработчиков нажатий.
     */
    private void initListeners() {
        soloEasyBtn.setOnClickListener(v ->
                showSymbolDialog(BotDifficulty.EASY));

        soloMediumBtn.setOnClickListener(v ->
                showSymbolDialog(BotDifficulty.MEDIUM));

        soloHardBtn.setOnClickListener(v ->
                showSymbolDialog(BotDifficulty.HARD));

        soloImpossibleBtn.setOnClickListener(v ->
                showSymbolDialog(BotDifficulty.IMPOSSIBLE));

        // Режим "С другом" — без выбора символа
        duoGameBtn.setOnClickListener(v ->
                startDuoGame());
    }

    /**
     * Показывает диалог выбора символа (X / O)
     * для одиночного режима.
     *
     * @param difficulty выбранная сложность бота
     */
    private void showSymbolDialog(BotDifficulty difficulty) {
        final String[] symbols = {"X", "O"};

        new AlertDialog.Builder(this)
                .setTitle("Выберите символ")
                .setItems(symbols, (dialog, which) ->
                        startSoloGame(difficulty, symbols[which]))
                .show();
    }

    /**
     * Запускает одиночную игру с ботом.
     *
     * @param difficulty   сложность бота
     * @param playerSymbol выбранный символ игрока
     */
    private void startSoloGame(BotDifficulty difficulty, String playerSymbol) {
        Intent intent = new Intent(this, XCrossGameActivity.class);
        intent.putExtra("gameMode", true);
        intent.putExtra("botDifficulty", difficulty.name());
        intent.putExtra("playerSymbol", playerSymbol);
        startActivity(intent);
    }

    /**
     * Запускает режим игры с другом.
     *
     * <p>
     * Символы фиксированы:
     * X ходит первым.
     * </p>
     */
    private void startDuoGame() {
        Intent intent = new Intent(this, XCrossGameActivity.class);
        intent.putExtra("gameMode", false);
        startActivity(intent);
    }
}
