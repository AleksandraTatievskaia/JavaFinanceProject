package com.example.trackerfinance;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

// Помечаем класс как таблицу для базы данных
@Entity(tableName = "transactions")
public class Transaction {

    // ID, который будет увеличиваться сам
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String category;
    private double amount;
    private String date;

    // Конструктор (Room будет использовать его)
    public Transaction(String category, double amount, String date) {
        this.category = category;
        this.amount = amount;
        this.date = date;
    }

    // Геттеры и Сеттеры
    // Сеттер для ID (обязателен для Room)
    public void setId(int id) { this.id = id; }
    public int getId() { return id; }

    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }

    // Сеттеры для остальных полей
    public void setCategory(String category) { this.category = category; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setDate(String date) { this.date = date; }
}