package com.example.mvvm_lukashevich.presentations.utils;

import java.util.ArrayList;
import java.util.List;

public class DataNotifier {
    private static DataNotifier _instance;
    private List<Runnable> _listeners = new ArrayList<>();

    public static DataNotifier getInstance() {
        if (_instance == null) {
            _instance = new DataNotifier();
        }
        return _instance;
    }

    public void subscribe(Runnable listener) {
        _listeners.add(listener);
    }

    public void notifyUpdate() {
        for (Runnable listener : _listeners) {
            listener.run();
        }
    }
}