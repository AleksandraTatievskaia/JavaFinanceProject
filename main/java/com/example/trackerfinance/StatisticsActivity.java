package com.example.trackerfinance;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class StatisticsActivity extends AppCompatActivity {

    private LinearLayout llCategories;
    private TextView tvMonthExpenses;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        llCategories = findViewById(R.id.llCategories);
        tvMonthExpenses = findViewById(R.id.tvMonthExpenses);

        // МЕНЮ
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        // Устанавливаем, что сейчас выбрана иконка статистики
        bottomNav.setSelectedItemId(R.id.nav_stats);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                // Переход на главный экран
                startActivity(new Intent(this, MainActivity.class));
                finish(); // Закрываем статистику, чтобы не копить окна
                return true;
            } else if (id == R.id.nav_stats) {
                // Мы уже здесь
                return true;
            } else if (id == R.id.nav_settings) {
                // Переход в настройки
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }
            return false;
        });

        loadStatistics();
    }

    @Override
    protected void onResume() {
        super.onResume();

        CurrencyConverter converter = new CurrencyConverter(this);

        if (converter.isCacheExpired()) {
            // обновляем курсы, потом загружаем статистику
            converter.updateRates(this::loadStatistics);
        } else {
            loadStatistics();
        }
    }


    private void loadStatistics() {
        TransactionDao dao = AppDatabase.getInstance(this).transactionDao();
        CurrencyConverter converter = new CurrencyConverter(this); // теперь актуальный после обновления

        String currency = SettingsManager.getCurrency(this);
        double rate = converter.getRate(currency); // курс к рублю

        // 1. Общая сумма трат
        double totalExpenseRub = Math.abs(dao.getTotalExpense()); // в рублях
        double totalExpenseConverted = currency.equals("₽") ? totalExpenseRub : totalExpenseRub / rate;
        tvMonthExpenses.setText(String.format("%.0f %s", totalExpenseConverted, currency));

        // 2. Топ категорий берем из DAO LIMIT 5
        List<TransactionDao.CategorySum> topCats = dao.getTopCategories();
        llCategories.removeAllViews();

        for (TransactionDao.CategorySum cat : topCats) {
            double catAmountConverted = currency.equals("₽") ? cat.total : cat.total / rate;
            int percent = (int) ((catAmountConverted / totalExpenseConverted) * 100);
            addCategoryView(cat.category, catAmountConverted, percent);
        }
    }

    private void addCategoryView(String name, double amount, int percent) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_category_stat, llCategories, false);

        TextView tvName = view.findViewById(R.id.tvCatName);
        TextView tvPercent = view.findViewById(R.id.tvCatPercent);
        ProgressBar pb = view.findViewById(R.id.pbCat);

        String currency = SettingsManager.getCurrency(this);
        tvName.setText(name + " (" + String.format("%.0f %s", amount, currency) + ")");
        tvPercent.setText(percent + "%");
        pb.setProgress(percent);

        llCategories.addView(view);
    }

}