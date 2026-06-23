package com.example.mvvm_lukashevich.datas.callbacks;

public interface MyResponseCallback {
    void onComplete(String result);
    void onError(String error);
}