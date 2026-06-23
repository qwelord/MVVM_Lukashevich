package com.example.mvvm_lukashevich.domains.models;

public class Day {
    public String name;
    public Integer temp;
    public String condition;

    public Day(String name, int temp, String condition) {
        this.name = name;
        this.temp = temp;
        this.condition = condition;
    }

    public String getTemp() {
        return this.temp + "°";
    }
}