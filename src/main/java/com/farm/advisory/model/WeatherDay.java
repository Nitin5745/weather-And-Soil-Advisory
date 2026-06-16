package com.farm.advisory.model;

public class WeatherDay {

    private String date;
    private double minTemp;
    private double maxTemp;
    private String condition;
    private int rainChance;

    public WeatherDay() {
    }

    public WeatherDay(String date, double minTemp, double maxTemp, String condition, int rainChance) {
        this.date = date;
        this.minTemp = minTemp;
        this.maxTemp = maxTemp;
        this.condition = condition;
        this.rainChance = rainChance;
    }

    public String getDate() {
        return date;
    }

    public double getMinTemp() {
        return minTemp;
    }

    public double getMaxTemp() {
        return maxTemp;
    }

    public String getCondition() {
        return condition;
    }

    public int getRainChance() {
        return rainChance;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setMinTemp(double minTemp) {
        this.minTemp = minTemp;
    }

    public void setMaxTemp(double maxTemp) {
        this.maxTemp = maxTemp;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public void setRainChance(int rainChance) {
        this.rainChance = rainChance;
    }
}
