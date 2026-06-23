package com.example.mvvm_lukashevich.presentations;

import com.example.mvvm_lukashevich.R;

public class WeatherIconMapper {
    public static int getIcon(String condition) {
        if (condition == null) return R.drawable.ic_unknown;
        switch (condition.toLowerCase()) {
            case "clear": return R.drawable.ic_sunny;
            case "partly-cloudy": return R.drawable.ic_partly_cloudy;
            case "cloudy": return R.drawable.ic_cloudy;
            case "overcast": return R.drawable.ic_overcast;
            case "light-rain": return R.drawable.ic_light_rain;
            case "rain": return R.drawable.ic_rain;
            case "heavy-rain": return R.drawable.ic_heavy_rain;
            case "snow": return R.drawable.ic_snow;
            default: return R.drawable.ic_unknown;
        }
    }
}