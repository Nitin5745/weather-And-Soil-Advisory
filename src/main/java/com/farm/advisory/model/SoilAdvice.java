package com.farm.advisory.model;

import java.util.List;

public class SoilAdvice {

    private String riskLevel;
    private String message;
    private List<String> actions;
    private String irrigationAdvice;
    private String fertilizerAdvice;

    public SoilAdvice() {
    }

    public SoilAdvice(String riskLevel, String message, List<String> actions, String irrigationAdvice, String fertilizerAdvice) {
        this.riskLevel = riskLevel;
        this.message = message;
        this.actions = actions;
        this.irrigationAdvice = irrigationAdvice;
        this.fertilizerAdvice = fertilizerAdvice;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public String getMessage() {
        return message;
    }

    public List<String> getActions() {
        return actions;
    }

    public String getIrrigationAdvice() {
        return irrigationAdvice;
    }

    public String getFertilizerAdvice() {
        return fertilizerAdvice;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setActions(List<String> actions) {
        this.actions = actions;
    }

    public void setIrrigationAdvice(String irrigationAdvice) {
        this.irrigationAdvice = irrigationAdvice;
    }

    public void setFertilizerAdvice(String fertilizerAdvice) {
        this.fertilizerAdvice = fertilizerAdvice;
    }
}
