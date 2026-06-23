package com.example.mvvm_lukashevich.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.mvvm_lukashevich.datas.apis.WeatherApi;
import com.example.mvvm_lukashevich.datas.apis.WeatherResponse;
import com.example.mvvm_lukashevich.datas.callbacks.MyResponseCallback;
import com.example.mvvm_lukashevich.domains.models.Day;
import com.google.gson.GsonBuilder;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DayViewModel extends ViewModel {
    private MutableLiveData<List<Day>> days = new MutableLiveData<>();
    public LiveData<List<Day>> getDays() { return days; }

    private MutableLiveData<String> nowTemp = new MutableLiveData<>();
    public LiveData<String> getNowTemp() { return nowTemp; }

    private MutableLiveData<String> condition = new MutableLiveData<>();
    public LiveData<String> getCondition() { return condition; }

    private WeatherResponse fullResponse;

    public void loadWeather(double lat, double lon) {
        WeatherApi weatherApi = new WeatherApi(lat, lon, new MyResponseCallback() {
            @Override
            public void onComplete(String result) {
                parseWeatherResponse(result);
            }

            @Override
            public void onError(String error) {
                condition.setValue("Ошибка: " + error);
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

        days.setValue(daysList);

        if (fullResponse.getFact() != null) {
            nowTemp.setValue(fullResponse.getFact().getTemperature() + "°");
            condition.setValue(fullResponse.getFact().getCondition());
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