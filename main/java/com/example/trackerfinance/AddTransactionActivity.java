package com.example.trackerfinance;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * ACTIVITY: ЭКРАН ДОБАВЛЕНИЯ ОПЕРАЦИИ
 * Отвечает за ввод данных пользователем и сохранение их в базу Room.
 */
public class AddTransactionActivity extends AppCompatActivity {

    // Поля ввода и элементы интерфейса
    private LinearLayout layoutCategories;
    private EditText etAmount;
    private ChipGroup categoryChipGroup;
    private boolean isIncome = false; // Флаг: true - доход, false - расход
    private CurrencyConverter converter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        // --- 1. СВЯЗКА С ДИЗАЙНОМ (Инициализация) ---
        layoutCategories = findViewById(R.id.layoutCategories);
        etAmount = findViewById(R.id.etAmount);
        categoryChipGroup = findViewById(R.id.categoryChipGroup);
        MaterialButtonToggleGroup toggleGroup = findViewById(R.id.toggleGroup);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnCancel = findViewById(R.id.btnCancel);

        // Кнопка "Назад" - просто закрывает текущее окно
        btnCancel.setOnClickListener(v -> finish());

        // --- 2. ЛОГИКА ПЕРЕКЛЮЧАТЕЛЯ (ДОХОД / РАСХОД) ---
        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return; // Игнорируем промежуточные состояния

            if (checkedId == R.id.btnTypeIncome) {
                isIncome = true;
                // Если это ДОХОД — прячем список категорий
                layoutCategories.setVisibility(View.GONE);
            } else {
                isIncome = false;
                // Если это РАСХОД — показываем кнопки с категориями
                layoutCategories.setVisibility(View.VISIBLE);
            }
        });

        // Слушатель на кнопку сохранения
        btnSave.setOnClickListener(v -> saveTransaction());
    }

    /**
     * Жизненный цикл: срабатывает при каждом появлении экрана.
     * Проверяем, не пора ли обновить курсы валют.
     */
    @Override
    protected void onStart() {
        super.onStart();
        converter = new CurrencyConverter(this);

        if (converter.isCacheExpired()) {
            // Если курсы старые — берем из интернета и обновляем UI
            converter.updateRates(this::refreshUI);
        } else {
            // Если курсы свежие — обновляем подсказку (Hint)
            refreshUI();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // если пользователь сходил в настройки и сменил валюту
        refreshUI();
    }

    /**
     * Обновляет визуальную часть (например, пишет в поле ввода "0 $" или "0 ₽")
     */
    private void refreshUI() {
        String currency = SettingsManager.getCurrency(this);
        etAmount.setHint("0 " + currency);
    }

    /**
     * ГЛАВНЫЙ МЕТОД: Валидация и сохранение в базу данных
     */
    private void saveTransaction() {
        // 1. Проверяем, ввел ли пользователь хоть какие-то цифры
        String amountText = etAmount.getText().toString().trim();
        if (amountText.isEmpty()) {
            Toast.makeText(this, "Введите сумму", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Определяем категорию
        String category = "Доход"; // По умолчанию для доходов
        if (!isIncome) {
            // Если это расход, смотрим, какой "Chip" (кнопка) выбран
            int checkedChipId = categoryChipGroup.getCheckedChipId();
            if (checkedChipId != View.NO_ID) {
                Chip selectedChip = findViewById(checkedChipId);
                // берем текст "🥦 Продукты" и превращаем его просто в "Продукты"
                category = selectedChip.getText().toString().replaceAll("^[^A-Za-zА-Яа-я]+\\s*", "");
            } else {
                Toast.makeText(this, "Выберите категорию", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // 3. Превращаем текст суммы в число
        double value;
        try {
            value = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Неверная сумма", Toast.LENGTH_SHORT).show();
            return;
        }

        // 4. расходы в базе хранятся со знаком МИНУС
        if (!isIncome) value = -value;

        // 5. Получаем текущую дату в удобном формате
        String date = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date());

        // 6. Создаем объект Транзакции (наша Entity)
        Transaction transaction = new Transaction(category, value, date);

        // 7. ЗАПИСЬ В БАЗУ ДАННЫХ (Room)
        AppDatabase db = AppDatabase.getInstance(this); // получаем доступ к БД через метод, чтобы получить единств экземпляр
        TransactionDao dao = db.transactionDao(); // берем инструмент DAO
        dao.insert(transaction); // Эта строка отправляет данные в SQL-таблицу

        // Уведомляем пользователя и закрываем экран
        Toast.makeText(this, "Операция добавлена", Toast.LENGTH_SHORT).show();
        finish();
    }
}