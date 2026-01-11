package com.example.trackerfinance;

import android.content.Context;
import android.content.SharedPreferences;

// Какие настройки сохраняются после закрытия приложения
public class SettingsManager {

    private static final String PREFS_NAME = "app_settings";
    private static final String KEY_CURRENCY = "currency";

    /**
     * СОХРАНЕНИЕ ВАЛЮТЫ:
     * Вызывается из SettingsActivity, когда пользователь нажимает на кнопку
     */
    public static void setCurrency(Context context, String currency) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_CURRENCY, currency).apply();
    }
    /**
     * ЧТЕНИЕ ВАЛЮТЫ:
     * Вызывается из MainActivity, StatisticsActivity и AddTransactionActivity,
     * чтобы понять, в чем сейчас считать деньги.
     */
    public static String getCurrency(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_CURRENCY, "₽"); // по умолчанию рубль
    }
}
