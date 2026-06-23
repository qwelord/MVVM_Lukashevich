package com.example.mvvm_lukashevich.presentations;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mvvm_lukashevich.R;
import com.example.mvvm_lukashevich.domains.models.Day;
import com.example.mvvm_lukashevich.viewmodels.HourlyViewModel;

public class HourlyActivity extends AppCompatActivity {
    private HourlyViewModel viewModel;
    private HourlyAdapter adapter;

    public static void start(Context context, Day day) {
        Intent intent = new Intent(context, HourlyActivity.class);
        intent.putExtra("date", day.getForecast().getDate());
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hourly);

        viewModel = new ViewModelProvider(this).get(HourlyViewModel.class);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewHourly);
        adapter = new HourlyAdapter();
        recyclerView.setAdapter(adapter);

        String date = getIntent().getStringExtra("date");
        viewModel.loadHourlyData(date);

        viewModel.getHourlyItems().observe(this, items -> {
            if (items != null) {
                adapter.setItems(items);
            } else {
                adapter.setItems(new java.util.ArrayList<>());
            }
        });
    }
}