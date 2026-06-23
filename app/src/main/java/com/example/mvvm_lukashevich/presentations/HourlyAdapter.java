package com.example.mvvm_lukashevich.presentations;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mvvm_lukashevich.R;
import com.example.mvvm_lukashevich.databinding.ItemHourBinding;
import com.example.mvvm_lukashevich.viewmodels.HourlyViewModel;

import java.util.ArrayList;
import java.util.List;

public class HourlyAdapter extends RecyclerView.Adapter<HourlyAdapter.HourlyViewHolder> {
    private List<HourlyViewModel.HourlyItem> items = new ArrayList<>();

    @NonNull
    @Override
    public HourlyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHourBinding binding = DataBindingUtil.inflate(
                LayoutInflater.from(parent.getContext()),
                R.layout.item_hour,
                parent,
                false
        );
        return new HourlyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HourlyViewHolder holder, int position) {
        HourlyViewModel.HourlyItem item = items.get(position);
        holder.binding.setHour(item);
        holder.binding.executePendingBindings();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void setItems(List<HourlyViewModel.HourlyItem> items) {
        if (items == null) {
            this.items = new ArrayList<>();
        } else {
            this.items = items;
        }
        notifyDataSetChanged();
    }

    static class HourlyViewHolder extends RecyclerView.ViewHolder {
        final ItemHourBinding binding;

        public HourlyViewHolder(ItemHourBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}