package com.example.mvvm_lukashevich.datas.databases;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.mvvm_lukashevich.domains.models.Day;

import java.util.ArrayList;
import java.util.List;

public class WeatherContext {

    public static ArrayList<Day> allDays() {
        ArrayList<Day> days = new ArrayList<>();
        Cursor cursor = DbContext.sqliteDatabase.query(
                "Days", null, null, null, null, null, null
        );
        if (!cursor.moveToFirst()) {
            cursor.close();
            return days;
        }
        do {
            Day day = new Day(
                    cursor.getString(1),
                    cursor.getInt(2),
                    cursor.getString(3)
            );
            days.add(day);
        } while (cursor.moveToNext());
        cursor.close();
        return days;
    }

    public static void Save(List<Day> days) {
        DbContext.sqliteDatabase.delete("Days", null, null);
        for (Day day : days) {
            ContentValues cvDay = new ContentValues();
            cvDay.put("Name", day.name);
            cvDay.put("Temp", day.temp);
            cvDay.put("Condition", day.condition);
            DbContext.sqliteDatabase.insert("Days", null, cvDay);
        }
    }
}