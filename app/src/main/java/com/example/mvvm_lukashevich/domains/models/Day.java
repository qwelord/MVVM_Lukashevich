package com.example.mvvm_lukashevich.domains.models;

import com.example.mvvm_lukashevich.datas.apis.WeatherResponse;

public class Day {
    public String name;
    public Integer temp;
    public String condition;
    private WeatherResponse.Forecast forecast;

    public Day(String name, int temp, String condition) {
        this.name = name;
        this.temp = temp;
        this.condition = condition;
    }

    public String getTemp() {
        return this.temp + "°";
    }

    public WeatherResponse.Forecast getForecast() {
        return forecast;
    }

    public void setForecast(WeatherResponse.Forecast forecast) {
        this.forecast = forecast;
    }
}