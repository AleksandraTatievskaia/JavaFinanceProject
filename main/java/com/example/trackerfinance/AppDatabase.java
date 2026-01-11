package com.example.trackerfinance;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// Указываем, какие таблицы (Entities) есть в базе
@Database(entities = {Transaction.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {

    // Этот метод связывает базу и команды (DAO)
    public abstract TransactionDao transactionDao();

    /**
     * ПЕРЕМЕННАЯ instance (Статическая):
     * Здесь будет храниться единственный экземпляр базы данных на всё приложение.
     * Это нужно, чтобы не открывать файл базы данных многократно (экономим память).
     */
    private static AppDatabase instance;

    // метод, гаран-ий, что база будет создана 1 раз
    public static AppDatabase getInstance(Context context) {
        if (instance == null) { // при первом запуске
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "finance_db")
                    .allowMainThreadQueries() // Позволяет запускать простые запросы в главном потоке
                    .build();
        }
        return instance; // возвращаем БД
    }
}