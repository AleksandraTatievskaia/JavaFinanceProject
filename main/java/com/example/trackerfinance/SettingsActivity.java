package com.example.trackerfinance;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButtonToggleGroup;

/**
 * ЭКРАН НАСТРОЕК:
 * Позволяет пользователю выбрать валюту и очистить базу данных.
 */
public class SettingsActivity extends AppCompatActivity {

    private MaterialButtonToggleGroup toggleCurrency;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // ---------- 1. НАВИГАЦИЯ (Нижнее меню) ----------
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_settings); // Подсвечиваем текущую вкладку

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                // Переход на главный экран
                startActivity(new Intent(this, MainActivity.class));
                finish(); // Закрываем экран настроек
                return true;
            } else if (id == R.id.nav_stats) {
                // Переход на экран статистики
                startActivity(new Intent(this, StatisticsActivity.class));
                finish();
                return true;
            }
            return true;
        });

        // ---------- 2. ПЕРЕКЛЮЧАТЕЛЬ ВАЛЮТЫ ----------
        toggleCurrency = findViewById(R.id.toggleCurrency);

        // При открытии экрана узнаем, какая валюта сохранена в памяти сейчас,
        // и "нажимаем" соответствующую кнопку в группе.
        String currentCurrency = SettingsManager.getCurrency(this);
        switch (currentCurrency) {
            case "$": toggleCurrency.check(R.id.btnUSD); break;
            case "€": toggleCurrency.check(R.id.btnEUR); break;
            case "₸": toggleCurrency.check(R.id.btnKZT); break;
            default: toggleCurrency.check(R.id.btnRUB); break;
        }

        // Слушатель нажатий на кнопки валют
        toggleCurrency.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return; // Игнорируем, если кнопка была "отжата"

            String symbol;
            // Определяем, какой символ соответствует нажатой кнопке
            if (checkedId == R.id.btnUSD) {
                symbol = "$";
            } else if (checkedId == R.id.btnEUR) {
                symbol = "€";
            } else if (checkedId == R.id.btnKZT) {
                symbol = "₸";
            } else {
                symbol = "₽";
            }

            // СОХРАНЯЕМ ВЫБОР: через SettingsManager записываем символ в SharedPreferences
            SettingsManager.setCurrency(this, symbol);
        });


        // ---------- 3. ПОЛНАЯ ОЧИСТКА ДАННЫХ ----------
        findViewById(R.id.cardClearAll).setOnClickListener(v -> {
            // Создаем диалоговое окно для подтверждения (защита от случайного нажатия)
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Очистить все операции")
                    .setMessage("Вы уверены? Все данные будут удалены без возможности восстановления.")
                    .setPositiveButton("Да", (dialog, which) -> {
                        // Если пользователь нажал "Да", связываемся с базой и вызываем команду удаления
                        AppDatabase db = AppDatabase.getInstance(this);
                        TransactionDao dao = db.transactionDao();
                        dao.deleteAll(); // Удаляет все записи из таблицы transactions
                    })
                    .setNegativeButton("Отмена", null) // Просто закрывает диалог
                    .show();
        });
    }
}