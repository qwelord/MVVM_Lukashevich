package com.example.mvvm_lukashevich.viewmodels;

import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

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

public class DayViewModel extends ViewModel {
    private MutableLiveData<List<Day>> _days = new MutableLiveData<>();
    public LiveData<List<Day>> days = _days;

    private MutableLiveData<String> _nowTemp = new MutableLiveData<>();
    public LiveData<String> nowTemp = _nowTemp;

    private MutableLiveData<String> _condition = new MutableLiveData<>();
    public LiveData<String> condition = _condition;

    private WeatherResponse fullResponse;

    public DayViewModel() {
        loadDays();
        DataNotifier.getInstance().subscribe(() -> loadDays());
    }

    public void loadDays() {
        new Thread(() -> {
            List<Day> days = WeatherContext.allDays();
            new Handler(Looper.getMainLooper()).post(() -> {
                _days.setValue(days);
                if (!days.isEmpty()) {
                    _nowTemp.setValue(days.get(0).temp + "°");
                    _condition.setValue(days.get(0).condition);
                }
            });
        }).start();
    }

    public void loadWeather(double lat, double lon) {
        WeatherApi weatherApi = new WeatherApi(lat, lon, new MyResponseCallback() {
            @Override
            public void onComplete(String result) {
                parseWeatherResponse(result);
            }

            @Override
            public void onError(String error) {
                _condition.setValue("Ошибка: " + error);
            }
        });
        weatherApi.execute();
    }

    private void parseWeatherResponse(String result) {
        fullResponse = new GsonBuilder().create().fromJson(result, WeatherResponse.class);
        List<Day> daysList = new ArrayList<>();

        if (fullResponse.getForecasts() != null) {
            for (WeatherResponse.Forecast forecast : fullResponse.getForecasts()) {
                if (forecast.getHours() == null || forecast.getHours().isEmpty()) continue;
                Integer avgTemp = calculateAverageTemp(forecast.getHours());
                String nameDay = getDayOfWeek(forecast.getDate());
                String dayCondition = getDayCondition(forecast.getHours());
                Day day = new Day(nameDay, avgTemp, dayCondition);
                day.setForecast(forecast);
                daysList.add(day);
            }
        }

        WeatherContext.Save(daysList);
        DataNotifier.getInstance().notifyUpdate();

        if (fullResponse.getFact() != null) {
            _nowTemp.setValue(fullResponse.getFact().getTemperature() + "°");
            _condition.setValue(fullResponse.getFact().getCondition());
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