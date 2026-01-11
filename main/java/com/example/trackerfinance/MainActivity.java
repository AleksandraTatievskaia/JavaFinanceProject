package com.example.trackerfinance;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import java.util.List;

/**
 * ГЛАВНЫЙ ЭКРАН: Отображает баланс, доходы, расходы и список последних операций.
 */
public class MainActivity extends AppCompatActivity {

    private RecyclerView rvTransactions;
    private TextView tvTotalBalance, tvIncome, tvExpense;
    private TextView tvEmpty;
    private CurrencyConverter converter;
    private String currentCurrency; // Текущий символ валюты ($, ₽ и т.д.)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация UI
        tvTotalBalance = findViewById(R.id.tvTotalBalance);
        tvIncome = findViewById(R.id.tvIncome);
        tvExpense = findViewById(R.id.tvExpense);
        rvTransactions = findViewById(R.id.rvTransactions);
        tvEmpty = findViewById(R.id.tvEmpty);

        // Настраиваем RecyclerView (список должен идти вертикально один за другим)
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));

        // Кнопка добавления
        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(view ->
                startActivity(new Intent(MainActivity.this, AddTransactionActivity.class)));

        // Нижнее меню
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_home); // подсветка

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_stats) {
                startActivity(new Intent(this, StatisticsActivity.class));
                return true;
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }
            return id == R.id.nav_home;
        });

        // Инициализация конвертера
        converter = new CurrencyConverter(this);
    }

    /**
     * Выполняется при запуске экрана (перед тем, как пользователь его увидит)
     */
    @Override
    protected void onStart() {
        super.onStart();
        // Узнаем, какую валюту выбрал пользователь в настройках
        currentCurrency = SettingsManager.getCurrency(this);

        // Обновляем курсы
        if (converter.isCacheExpired()) {
            converter.updateRates(this::refreshUI);
        } else {
            refreshUI();
        }
    }
    /**
     * Выполняется, когда пользователь возвращается на экран
     */
    @Override
    protected void onResume() {
        super.onResume();
        // Если валюту поменяли в настройках
        String currency = SettingsManager.getCurrency(this);
        if (!currency.equals(currentCurrency)) {
            currentCurrency = currency;
        }
        refreshUI();
    }
    /**
     * ГЛАВНЫЙ МЕТОД ОБНОВЛЕНИЯ ДАННЫХ
     */
    private void refreshUI() {
        AppDatabase db = AppDatabase.getInstance(this);
        TransactionDao dao = db.transactionDao();

        double balance = dao.getTotalBalance();
        double income = dao.getTotalIncome();
        double expense = dao.getTotalExpense();
        List<Transaction> transactions = dao.getAllTransactions();

        // Пустое состояние
        if (transactions.isEmpty()) {
            rvTransactions.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            rvTransactions.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
        }

        // Делим рубли на курс и выводим на экран (округляем до целых — %.0f)
        double rate = converter.getRate(currentCurrency);
        tvTotalBalance.setText(String.format("%.0f %s", balance / rate, currentCurrency));
        tvIncome.setText(String.format("+%.0f %s", income / rate, currentCurrency));
        tvExpense.setText(String.format("%.0f %s", expense / rate, currentCurrency));

        // Адаптер для корректного отображения
        TransactionAdapter adapter = new TransactionAdapter(transactions, currentCurrency, converter);
        adapter.setOnTransactionLongClickListener(transaction -> {
            new AlertDialog.Builder(this)
                    .setTitle("Удаление операции")
                    .setMessage("Вы уверены, что хотите удалить эту операцию?")
                    .setPositiveButton("Да", (dialog, which) -> {
                        dao.delete(transaction);
                        Toast.makeText(this, "Операция удалена", Toast.LENGTH_SHORT).show();
                        refreshUI();
                    })
                    .setNegativeButton("Нет", null)
                    .show();
        });
        rvTransactions.setAdapter(adapter); // список адаптеру для заполнения
    }
}
