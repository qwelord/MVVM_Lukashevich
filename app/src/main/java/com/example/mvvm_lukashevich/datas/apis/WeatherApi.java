package com.example.mvvm_lukashevich.datas.apis;

import android.os.AsyncTask;
import android.util.Log;

import com.example.mvvm_lukashevich.datas.callbacks.MyResponseCallback;

import org.jsoup.Connection;
import org.jsoup.Jsoup;

import java.io.IOException;

public class WeatherApi extends AsyncTask<Void, Void, String> {
    private String url;
    private MyResponseCallback callback;

    public WeatherApi(double lat, double lon, MyResponseCallback callback) {
        this.url = "https://api.weather.yandex.ru/v2/forecast?lat=" + lat + "&lon=" + lon;
        this.callback = callback;
    }

    @Override
    protected String doInBackground(Void... voids) {
        try {
            Connection.Response response = Jsoup.connect(url)
                    .ignoreContentType(true)
                    .ignoreHttpErrors(true)
                    .method(Connection.Method.GET)
                    .header("X-Yandex-Weather-Key", "2b61b700-8157-4282-b0a4-276e65f9d547")
                    .execute();
            return response.statusCode() == 200 ?
                    response.body() : "Error: " + response.body();
        } catch (IOException e) {
            return "Error: " + e.getMessage();
        }
    }

    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
        if (result.startsWith("Error")) {
            Log.e("WeatherApi", result);
            if (callback != null) {
                callback.onError(result);
            }
        } else {
            Log.d("WeatherApi", result);
            if (callback != null) {
                callback.onComplete(result);
            }
        }
    }
}