package com.example.mvvm_lukashevich.presentations;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.example.mvvm_lukashevich.R;
import com.example.mvvm_lukashevich.databinding.ActivityMainBinding;
import com.example.mvvm_lukashevich.viewmodels.DayViewModel;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    ActivityMainBinding binding;
    DayViewModel viewModel;
    DayAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main);
        viewModel = new ViewModelProvider(this).get(DayViewModel.class);
        binding.setViewModel(viewModel);
        binding.setLifecycleOwner(this);
        setupRecyclerView();
    }

    private void setupRecyclerView() {
        if (adapter == null) {
            adapter = new DayAdapter();
            binding.recyclerView.setAdapter(adapter);
        } else {
            adapter = (DayAdapter) binding.recyclerView.getAdapter();
        }

        viewModel.getDays().observe(this, days -> {
            if (days != null) {
                adapter.setDays(days);
            } else {
                adapter.setDays(new ArrayList<>());
            }
        });
    }
}