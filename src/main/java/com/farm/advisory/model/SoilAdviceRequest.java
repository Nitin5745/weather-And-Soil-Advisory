package com.farm.advisory.model;

public class SoilAdviceRequest {

    private String soilType;
    private int moisture;
    private String crop;
    private int daysSinceRain;

    public SoilAdviceRequest() {
    }

    public SoilAdviceRequest(String soilType, int moisture, String crop, int daysSinceRain) {
        this.soilType = soilType;
        this.moisture = moisture;
        this.crop = crop;
        this.daysSinceRain = daysSinceRain;
    }

    public String getSoilType() {
        return soilType;
    }

    public int getMoisture() {
        return moisture;
    }

    public String getCrop() {
        return crop;
    }

    public int getDaysSinceRain() {
        return daysSinceRain;
    }

    public void setSoilType(String soilType) {
        this.soilType = soilType;
    }

    public void setMoisture(int moisture) {
        this.moisture = moisture;
    }

    public void setCrop(String crop) {
        this.crop = crop;
    }

    public void setDaysSinceRain(int daysSinceRain) {
        this.daysSinceRain = daysSinceRain;
    }
}
