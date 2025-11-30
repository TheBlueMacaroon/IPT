package com.example.weatherapp;

public class ForecastItem {
    private String time;
    private String iconUrl;
    private String temperature;

    public ForecastItem(String time, String iconUrl, String temperature) {
        this.time = time;
        this.iconUrl = iconUrl;
        this.temperature = temperature;
    }

    public String getTime() {
        return time;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public String getTemperature() {
        return temperature;
    }
}
