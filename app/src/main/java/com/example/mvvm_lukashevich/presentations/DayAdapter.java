package com.example.mvvm_lukashevich.presentations;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mvvm_lukashevich.R;
import com.example.mvvm_lukashevich.databinding.ItemDayBinding;
import com.example.mvvm_lukashevich.domains.models.Day;

import java.util.ArrayList;
import java.util.List;

public class DayAdapter extends RecyclerView.Adapter<DayAdapter.DayViewHolder> {
    private List<Day> days = new ArrayList<>();
    private OnDayClickListener listener;
    private static List<Day> cachedDays = new ArrayList<>();

    public interface OnDayClickListener {
        void onDayClick(Day day);
    }

    public DayAdapter(OnDayClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDayBinding binding = DataBindingUtil.inflate(
                LayoutInflater.from(parent.getContext()),
                R.layout.item_day,
                parent,
                false
        );
        return new DayViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        Day day = days.get(position);
        holder.bind(day);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onDayClick(day);
        });
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    public void setDays(List<Day> days) {
        if (days == null) {
            this.days = new ArrayList<>();
        } else {
            this.days = days;
            cachedDays = new ArrayList<>(days);
        }
        notifyDataSetChanged();
    }

    public static List<Day> getCachedDays() {
        return cachedDays;
    }

    static class DayViewHolder extends RecyclerView.ViewHolder {
        final ItemDayBinding binding;

        public DayViewHolder(ItemDayBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Day day) {
            binding.setDay(day);
            binding.executePendingBindings();
        }
    }
}