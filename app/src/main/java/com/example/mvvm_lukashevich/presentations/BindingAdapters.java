package com.example.mvvm_lukashevich.presentations;

import androidx.databinding.BindingAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mvvm_lukashevich.domains.models.Day;
import com.example.mvvm_lukashevich.viewmodels.HourlyViewModel;

import java.util.List;

public class BindingAdapters {

    @BindingAdapter("app:days")
    public static void setDays(RecyclerView recyclerView, List<Day> days) {
        if (recyclerView.getAdapter() instanceof DayAdapter) {
            ((DayAdapter) recyclerView.getAdapter()).setDays(days);
        }
    }

    @BindingAdapter("app:items")
    public static void setItems(RecyclerView recyclerView, List<HourlyViewModel.HourlyItem> items) {
        if (recyclerView.getAdapter() instanceof HourlyAdapter) {
            ((HourlyAdapter) recyclerView.getAdapter()).setItems(items);
        }
    }
}