package com.example.trackerfinance;

// Вспомогательный класс для отображения данных статистики
public class CategoryStat {
    public String name;
    public int percent; // 0-100
    public int color; // цвет прогресс-бара (например R.color.accent_teal)

    public CategoryStat(String name, int percent, int color) {
        this.name = name;
        this.percent = percent;
        this.color = color;
    }
}
