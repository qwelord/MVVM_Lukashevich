package com.example.mvvm_lukashevich.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.mvvm_lukashevich.datas.apis.WeatherResponse;
import com.example.mvvm_lukashevich.domains.models.Day;
import com.example.mvvm_lukashevich.presentations.DayAdapter;

import java.util.ArrayList;
import java.util.List;

public class HourlyViewModel extends ViewModel {
    private MutableLiveData<List<HourlyItem>> hourlyItems = new MutableLiveData<>();
    public LiveData<List<HourlyItem>> getHourlyItems() { return hourlyItems; }

    public void loadHourlyData(String date) {
        List<HourlyItem> items = new ArrayList<>();
        List<Day> days = DayAdapter.getCachedDays();
        if (days != null) {
            for (Day day : days) {
                if (day.getForecast() != null && day.getForecast().getDate().equals(date)) {
                    for (WeatherResponse.Hour hour : day.getForecast().getHours()) {
                        items.add(new HourlyItem(hour.getHour(), hour.getTemperature(), hour.getCondition()));
                    }
                    break;
                }
            }
        }
        hourlyItems.setValue(items);
    }

    public static class HourlyItem {
        public int hour;
        public int temp;
        public String condition;

        public HourlyItem(int hour, int temp, String condition) {
            this.hour = hour;
            this.temp = temp;
            this.condition = condition;
        }
    }
}