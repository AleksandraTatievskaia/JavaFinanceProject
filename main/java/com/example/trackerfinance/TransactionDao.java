package com.example.trackerfinance;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Delete;
import androidx.room.Query;
import java.util.List;

@Dao
public interface TransactionDao {

    // Добавить новую транзакцию (расход или доход) в базу
    @Insert
    void insert(Transaction transaction);

    // Получить ВСЕ записи. Сортируем "ORDER BY id DESC", чтобы новые были вверху списка
    @Query("SELECT * FROM transactions ORDER BY id DESC")
    List<Transaction> getAllTransactions();

    // Считаем общий баланс
    @Query("SELECT COALESCE(SUM(amount),0) FROM transactions")
    double getTotalBalance();

    // Считаем только ДОХОДЫ
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE amount > 0")
    double getTotalIncome();

    // Считаем только РАСХОДЫ
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE amount < 0")
    double getTotalExpense();

    // Удалить конкретную запись из базы
    @Delete
    void delete(Transaction transaction);

    // Полная очистка всей таблицы
    @Query("DELETE FROM transactions")
    void deleteAll();

    // Выборка расходов за конкретный месяц и год
    @Query("SELECT * FROM `transactions` WHERE amount < 0 AND strftime('%m', date) = :month AND strftime('%Y', date) = :year")
    List<Transaction> getExpensesForMonth(String month, String year);

    // Выборка доходов за конкретный месяц и год
    @Query("SELECT * FROM `transactions` WHERE amount > 0 AND strftime('%m', date) = :month AND strftime('%Y', date) = :year")
    List<Transaction> getIncomeForMonth(String month, String year);

    /**
     * ТОП КАТЕГОРИЙ:
     * 1. Берем только расходы (amount < 0).
     * 2. Группируем их по названиям (GROUP BY category).
     * 3. Считаем сумму по каждой группе (SUM(ABS(amount))).
     * 4. Сортируем от самых больших трат к меньшим.
     * 5. LIMIT 5 — берем только пять самых "затратных" категорий.
     */
    @Query("SELECT category, SUM(ABS(amount)) as total FROM transactions WHERE amount < 0 GROUP BY category ORDER BY total DESC LIMIT 5")
    List<CategorySum> getTopCategories();

    /**
     * Вспомогательный класс-контейнер.
     * Он нужен Room, чтобы упаковать результат запроса "Категория + Сумма"
     */
    class CategorySum {
        public String category; // Название (например, "Продукты")
        public double total;    // Сколько всего потрачено (например, 5000)
    }
}