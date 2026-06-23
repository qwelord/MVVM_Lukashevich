package com.example.mvvm_lukashevich.presentations;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.mvvm_lukashevich.R;
import com.example.mvvm_lukashevich.datas.databases.DbContext;
import com.example.mvvm_lukashevich.datas.databases.WeatherContext;
import com.example.mvvm_lukashevich.datas.workers.WeatherWorker;
import com.example.mvvm_lukashevich.databinding.ActivityMainBinding;
import com.example.mvvm_lukashevich.viewmodels.DayViewModel;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {
    private static final int LOCATION_PERMISSION_REQUEST = 100;
    private static final int NOTIFICATION_PERMISSION_REQUEST = 101;
    private ActivityMainBinding binding;
    private DayViewModel viewModel;
    private DayAdapter adapter;
    private FusedLocationProviderClient fusedLocationClient;
    private DbContext dbContext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dbContext = new DbContext(this);

        binding = DataBindingUtil.setContentView(this, R.layout.activity_main);
        viewModel = new ViewModelProvider(this).get(DayViewModel.class);
        binding.setViewModel(viewModel);
        binding.setLifecycleOwner(this);
        setupRecyclerView();

        if (WeatherContext.allDays().isEmpty()) {
            onStartWorkerNow();
        }

        onStartWorker();

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        checkLocationPermission();
        checkNotificationPermission();
        createNotificationChannel();
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_REQUEST);
            }
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "weather_channel",
                    "Weather Updates",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Notifications about weather updates");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void onStartWorkerNow() {
        OneTimeWorkRequest workRequest =
                new OneTimeWorkRequest.Builder(WeatherWorker.class)
                        .build();
        WorkManager.getInstance(this).enqueue(workRequest);
    }

    private void onStartWorker() {
        PeriodicWorkRequest workRequest =
                new PeriodicWorkRequest.Builder(WeatherWorker.class, 15, TimeUnit.MINUTES)
                        .build();
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "WeatherWorker",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
        );
    }

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
        } else {
            getLocation();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLocation();
            } else {
                Toast.makeText(this, "Location permission denied, using default coordinates", Toast.LENGTH_SHORT).show();
                viewModel.loadWeather(58.0, 56.0);
            }
        }
    }

    private void getLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        viewModel.loadWeather(location.getLatitude(), location.getLongitude());
                    } else {
                        Toast.makeText(this, "Unable to get location, using default", Toast.LENGTH_SHORT).show();
                        viewModel.loadWeather(58.0, 56.0);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Location error, using default", Toast.LENGTH_SHORT).show();
                    viewModel.loadWeather(58.0, 56.0);
                });
    }

    private void setupRecyclerView() {
        if (adapter == null) {
            adapter = new DayAdapter(day -> {
                HourlyActivity.start(this, day);
            });
            binding.recyclerView.setAdapter(adapter);
        } else {
            adapter = (DayAdapter) binding.recyclerView.getAdapter();
        }

        viewModel.days.observe(this, days -> {
            if (days != null) {
                adapter.setDays(days);
            } else {
                adapter.setDays(new java.util.ArrayList<>());
            }
        });
    }
}