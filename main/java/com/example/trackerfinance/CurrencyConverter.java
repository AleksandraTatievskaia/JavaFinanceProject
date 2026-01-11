package com.example.trackerfinance;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.util.Log;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.KeyStore;
import java.util.HashMap;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

/**
 * КЛАСС-КОНВЕРТЕР: Отвечает за загрузку курсов валют с сайта ЦБ РФ
 * и пересчет баланса пользователя.
 */
public class CurrencyConverter {

    // Имена файлов для сохранения данных в памяти телефона (Кэш)
    private static final String PREFS_NAME = "currency_cache";
    private static final String KEY_LAST_UPDATE = "last_update";

    // Официальный XML-источник курсов валют Центрального Банка России
    private static final String API_URL = "https://www.cbr-xml-daily.ru/daily.xml";

    private Context context;
    // Таблица "Ключ-Значение" для хранения курсов в памяти (например: "$" -> 91.5)
    private HashMap<String, Double> rates = new HashMap<>();

    public CurrencyConverter(Context context) {
        this.context = context;
        // При создании объекта сразу загружаем последние сохраненные курсы из памяти
        loadCache();
    }

    /**
     * Возвращает курс выбранной валюты по отношению к рублю.
     * Если это рубль — возвращаем 1. Если данных нет — тоже 1 (чтобы не умножать на 0).
     */
    // Мгновенно выдаем актуальное число
    public double getRate(String symbol) {
        if (symbol.equals("₽")) return 1.0;
        Double rate = rates.get(symbol);
        return rate != null ? rate : 1.0;
    }

    /**
     * ГЛАВНЫЙ МЕТОД: Скачивает свежие курсы из интернета.
     * Использует AsyncTask, так как запросы в сеть нельзя делать в главном потоке (UI thread).
     */
    public void updateRates(Runnable callback) {
        new AsyncTask<Void, Void, Boolean>() {

            // 1. Этот блок выполняется в фоновом режиме (не тормозит экран)
            @Override
            protected Boolean doInBackground(Void... voids) {
                try {
                    // Подключаемся к сайту ЦБ
                    URL url = new URL(API_URL);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    InputStream stream = conn.getInputStream();

                    // Настраиваем инструмент для чтения XML (DocumentBuilder)
                    DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
                    Document doc = builder.parse(stream);

                    // Ищем в XML все блоки с тегом <Valute>
                    NodeList valutes = doc.getElementsByTagName("Valute");
                    rates.clear(); // Очищаем старые курсы перед обновлением

                    for (int i = 0; i < valutes.getLength(); i++) {
                        org.w3c.dom.Element valuteElement = (org.w3c.dom.Element) valutes.item(i);

                        // Ищем данные не по номеру, а по имени тега — так надежнее!
                        String charCode = valuteElement.getElementsByTagName("CharCode").item(0).getTextContent();
                        String nominalStr = valuteElement.getElementsByTagName("Nominal").item(0).getTextContent();
                        String valueStr = valuteElement.getElementsByTagName("Value").item(0).getTextContent();

                        double nominal = Double.parseDouble(nominalStr.replace(",", "."));
                        double value = Double.parseDouble(valueStr.replace(",", "."));

                        // Вычисляем стоимость ОДНОГО тенге в рублях (должно получиться ~0.2)
                        double finalRate = value / nominal;

                        if (charCode.equals("USD")) rates.put("$", finalRate);
                        else if (charCode.equals("EUR")) rates.put("€", finalRate);
                        else if (charCode.equals("KZT")) {
                            rates.put("₸", finalRate);
                            // Добавим лог в консоль, чтобы ты увидела реальное число в Android Studio
                            android.util.Log.d("CURRENCY_DEBUG", "Курс 1 тенге: " + finalRate + " руб.");
                        }
                    }

                    // После успешного парсинга сохраняем новые данные в память телефона
                    saveCache();
                    return true;

                } catch (Exception e) {
                    // Если нет интернета или ошибка в XML — выводим лог
                    Log.e("CurrencyConverter", "Ошибка при обновлении курсов", e);
                    return false;
                }
            }

            // 2. Этот блок выполняется, когда загрузка завершена
            @Override
            protected void onPostExecute(Boolean success) {
                if (callback != null) callback.run(); // Запускаем обновление UI, если передано
            }
        }.execute();
    }

    /**
     * СОХРАНЕНИЕ: Записывает курсы в SharedPreferences, чтобы они были доступны без интернета.
     */
    private void saveCache() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        for (String key : rates.keySet()) {
            editor.putFloat(key, rates.get(key).floatValue());
        }
        // Запоминаем время обновления в миллисекундах
        editor.putLong(KEY_LAST_UPDATE, System.currentTimeMillis());
        editor.apply();
    }

    /**
     * ЗАГРУЗКА: Читает курсы из памяти при запуске приложения.
     * Значения по умолчанию стоят на случай самого первого запуска без сети.
     */
    private void loadCache() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        rates.put("$", (double) prefs.getFloat("$", 91.0f));
        rates.put("€", (double) prefs.getFloat("€", 98.0f));
        rates.put("₸", (double) prefs.getFloat("₸", 0.2f));
    }

    /**
     * ПРОВЕРКА: Нужно ли нам идти в интернет?
     * Возвращает true, если с момента последнего обновления прошло больше 24 часов.
     */
    public boolean isCacheExpired() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        long lastUpdate = prefs.getLong(KEY_LAST_UPDATE, 0);
        long oneDayInMs = 24 * 60 * 60 * 1000;
//        long oneDayInMs = 1;
        return System.currentTimeMillis() - lastUpdate > oneDayInMs;
//        return true;
    }
}