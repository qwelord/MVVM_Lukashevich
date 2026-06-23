package com.example.mvvm_lukashevich.datas.workers;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.mvvm_lukashevich.datas.apis.WeatherApi;
import com.example.mvvm_lukashevich.datas.apis.WeatherResponse;
import com.example.mvvm_lukashevich.datas.callbacks.MyResponseCallback;
import com.example.mvvm_lukashevich.datas.databases.WeatherContext;
import com.example.mvvm_lukashevich.domains.models.Day;
import com.example.mvvm_lukashevich.presentations.utils.DataNotifier;
import com.google.gson.GsonBuilder;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class WeatherWorker extends Worker {
    private String TAG = "WeatherWorker";
    private CountDownLatch _latch = new CountDownLatch(1);

    public WeatherWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "Выполнение запроса начато");
        try {
            WeatherApi weatherApi = new WeatherApi(58, 56, new MyResponseCallback() {
                @Override
                public void onComplete(String result) {
                    List<Day> daysList = new ArrayList<>();
                    WeatherResponse weatherResponse = new GsonBuilder().create().fromJson(
                            result,
                            WeatherResponse.class
                    );

                    if (weatherResponse.getForecasts() != null) {
                        for (WeatherResponse.Forecast forecast : weatherResponse.getForecasts()) {
                            if (forecast.getHours() == null || forecast.getHours().isEmpty()) continue;
                            Integer avgTemp = calculateAverageTemp(forecast.getHours());
                            String nameDay = getDayOfWeek(forecast.getDate());
                            String condition = getDayCondition(forecast.getHours());
                            Day day = new Day(nameDay, avgTemp, condition);
                            daysList.add(day);
                        }
                    }

                    WeatherContext.Save(daysList);
                    DataNotifier.getInstance().notifyUpdate();
                    _latch.countDown();
                }

                @Override
                public void onError(String error) {
                    Log.e(TAG, "Ошибка получения погоды: " + error);
                    _latch.countDown();
                }
            });
            weatherApi.execute();

            boolean completed = _latch.await(30, TimeUnit.SECONDS);
            if (!completed) {
                Log.e(TAG, "Request failed");
                return Result.failure();
            }

            return Result.success();

        } catch (InterruptedException e) {
            Log.e(TAG, "Worker interrupted: " + e.getMessage());
            return Result.failure();
        }
    }

    private Integer calculateAverageTemp(List<WeatherResponse.Hour> hours) {
        if (hours == null || hours.isEmpty()) return 0;
        float sumTemp = 0f;
        for (WeatherResponse.Hour hour : hours) {
            sumTemp += hour.getTemperature();
        }
        float avgTemp = sumTemp / hours.size();
        return Math.round(avgTemp);
    }

    private String getDayOfWeek(String dateString) {
        LocalDate date = LocalDate.parse(dateString);
        return date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }

    private String getDayCondition(List<WeatherResponse.Hour> hours) {
        if (hours == null || hours.isEmpty()) return "";
        Map<String, Integer> conditionCount = new HashMap<>();
        for (WeatherResponse.Hour hour : hours) {
            String cond = hour.getCondition();
            if (cond != null && !cond.isEmpty()) {
                conditionCount.put(cond, conditionCount.getOrDefault(cond, 0) + 1);
            }
        }
        String mostFrequentCondition = null;
        int maxCount = 0;
        for (Map.Entry<String, Integer> entry : conditionCount.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mostFrequentCondition = entry.getKey();
            }
        }
        return mostFrequentCondition;
    }
}