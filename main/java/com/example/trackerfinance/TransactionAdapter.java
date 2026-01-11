package com.example.trackerfinance;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * АДАПТЕР: Связующее звено между данными (List<Transaction>) и списком на экране (RecyclerView).
 */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    // ИНТЕРФЕЙС: Нужен, чтобы передать сигнал об удалении обратно в MainActivity
    public interface OnTransactionLongClickListener {
        void onLongClick(Transaction transaction);
    }

    private List<Transaction> transactionList; // Данные из базы, которые создаются в main
    private String currency;                    // Символ валюты ($, ₽...)
    private CurrencyConverter converter;        // Логика пересчета
    private OnTransactionLongClickListener longClickListener;

    // КОНСТРУКТОР: Получаем всё необходимое для работы от MainActivity
    public TransactionAdapter(List<Transaction> transactionList, String currency, CurrencyConverter converter) {
        this.transactionList = transactionList;
        this.currency = currency;
        this.converter = converter;
    }

    // Метод для назначения слушателя кликов (кнопка корзины)
    public void setOnTransactionLongClickListener(OnTransactionLongClickListener listener) {
        this.longClickListener = listener;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Создаем "пустую" карточку на основе XML-файла item_transaction
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        // БЕРЕМ ДАННЫЕ: Достаем одну транзакцию из списка по её позиции
        Transaction transaction = transactionList.get(position);

        // 1. КОНВЕРТАЦИЯ: Пересчитываем рубли в выбранную валюту
        double rate = converter.getRate(currency);
        double convertedAmount = transaction.getAmount() / rate;

        // 2. ЦВЕТ И ТЕКСТ: Если сумма < 0 — это расход (красный), если > 0 — доход (зеленый)
        if (transaction.getAmount() < 0) {
            // %.0f убирает лишние знаки после запятой
            holder.tvAmount.setText(String.format("%.0f %s", convertedAmount, currency));
            holder.tvAmount.setTextColor(Color.parseColor("#FF74B1")); // Розово-красный
        } else {
            holder.tvAmount.setText(String.format("+%.0f %s", convertedAmount, currency));
            holder.tvAmount.setTextColor(Color.parseColor("#20BF6B")); // Зеленый
        }

        // Устанавливаем текст категории и дату
        holder.tvCategoryName.setText(transaction.getCategory());
        holder.tvDate.setText(transaction.getDate());

        // 3. Превращаем текст категории в Эмодзи и Цвет фона
        String icon;
        int iconColor;
        switch (transaction.getCategory()) {
            case "Продукты": icon = "🥦"; iconColor = Color.parseColor("#FF9F43"); break;
            case "Такси":    icon = "🚕"; iconColor = Color.parseColor("#00D1FF"); break;
            case "Жилье":    icon = "🏠"; iconColor = Color.parseColor("#A55EEA"); break;
            case "Отдых":    icon = "🎭"; iconColor = Color.parseColor("#FF74B1"); break;
            case "Здоровье": icon = "💊"; iconColor = Color.parseColor("#EB3B5A"); break;
            case "Учеба":    icon = "📚"; iconColor = Color.parseColor("#20BF6B"); break;
            case "Шоппинг":  icon = "🛍"; iconColor = Color.parseColor("#F7B731"); break;
            case "Прочее":   icon = "🧩"; iconColor = Color.parseColor("#778ca3"); break;
            case "Доход":    icon = "💵"; iconColor = Color.parseColor("#20BF6B"); break;
            default:         icon = "❓"; iconColor = Color.parseColor("#778ca3"); break;
        }

        // Рисуем эмодзи и красим круглый фон за ним
        holder.tvCategoryIcon.setText(icon);
        if (holder.iconContainer.getBackground() != null) {
            holder.iconContainer.getBackground().setTint(iconColor);
        }

        // 4. удаление на иконке корзины
        holder.ivDelete.setOnClickListener(v -> {
            if (longClickListener != null) {
                // Отправляем сигнал в MainActivity
                longClickListener.onLongClick(transaction);
            }
        });
    }

    @Override
    public int getItemCount() {
        // сколько всего строк нужно нарисовать
        return transactionList.size();
    }

    /**
     * VIEWHOLDER: Класс-хранитель ссылок на элементы внутри одной карточки.
     * Чтобы не искать их через findViewById каждый раз
     */
    public static class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName, tvDate, tvAmount, tvCategoryIcon;
        FrameLayout iconContainer;
        ImageView ivDelete;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvCategoryIcon = itemView.findViewById(R.id.tvCategoryIcon);
            iconContainer = itemView.findViewById(R.id.iconContainer);
            ivDelete = itemView.findViewById(R.id.ivDelete);
        }
    }
}