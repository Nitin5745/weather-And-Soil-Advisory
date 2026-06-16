package com.farm.advisory.service;

import com.farm.advisory.model.SoilAdvice;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SoilAdvisoryService {

    public SoilAdvice buildAdvice(String soilType,
                                  double moisture,
                                  String crop,
                                  int daysSinceRain) {

        SoilAdvice advice = new SoilAdvice();
        List<String> actions = new ArrayList<>();

        // ---------- 1. Normalize inputs ----------
        String normalizedSoil = soilType == null ? "Loamy" : soilType.trim();
        String cropName = (crop == null || crop.isBlank()) ? "your crop" : crop.trim();

        if (daysSinceRain < 0) {
            daysSinceRain = 0;
        }
        if (moisture < 0) {
            moisture = 0;
        } else if (moisture > 100) {
            moisture = 100;
        }

        // ---------- 2. Set moisture thresholds by soil type ----------
        // These thresholds are approximate agronomic-style ranges.
        double dryThreshold;
        double wetThreshold;

        switch (normalizedSoil.toLowerCase()) {
            case "sandy":
                // sandy soils drain fast
                dryThreshold = 35;   // below this = dry
                wetThreshold = 75;   // above this = too wet
                break;
            case "clay":
            case "black":
                // clay/black soils hold more water
                dryThreshold = 40;
                wetThreshold = 85;
                break;
            case "red":
                dryThreshold = 35;
                wetThreshold = 80;
                break;
            case "loamy":
            default:
                dryThreshold = 38;
                wetThreshold = 80;
                break;
        }

        boolean veryDry = moisture < (dryThreshold - 5) || daysSinceRain >= 7;
        boolean dry = moisture < dryThreshold || daysSinceRain >= 5;
        boolean veryWet = moisture > (wetThreshold + 5);
        boolean wet = moisture > wetThreshold;

        // ---------- 3. Determine risk level & headline message ----------
        String riskLevel;
        String message;

        if (veryDry) {
            riskLevel = "High";
            message = "Soil is very dry and " + cropName + " is under moisture stress.";
        } else if (dry) {
            riskLevel = "Moderate";
            message = "Soil is getting dry. Plan irrigation for " + cropName + " soon.";
        } else if (veryWet) {
            riskLevel = "High";
            message = "Soil is waterlogged and roots may be stressed for " + cropName + ".";
        } else if (wet) {
            riskLevel = "Moderate";
            message = "Soil is on the wetter side. Avoid any extra irrigation right now.";
        } else {
            riskLevel = "Low";
            message = "Soil moisture is in a comfortable range for " + cropName + ".";
        }

        advice.setRiskLevel(riskLevel);
        advice.setMessage(message);

        // ---------- 4. Build recommended actions ----------
        // General moisture-based actions
        if (veryDry) {
            actions.add("Schedule irrigation within the next 12–24 hours, especially for young " + cropName + ".");
            actions.add("Use mulching (straw, crop residues, dry leaves) to reduce further evaporation.");
            actions.add("Avoid applying full dose of nitrogen fertilizer on very dry soil; split or delay it.");
        } else if (dry) {
            actions.add("Plan irrigation in the next 1–2 days depending on crop stage and weather.");
            actions.add("Check soil moisture at root depth (5–10 cm), not just at the surface.");
        } else if (veryWet) {
            actions.add("Improve field drainage where possible to remove standing water.");
            actions.add("Delay irrigation completely until soil moisture comes back to normal.");
            actions.add("Avoid nitrogen-rich fertilizers until waterlogging reduces.");
        } else if (wet) {
            actions.add("Do not irrigate now; allow soil to lose some moisture naturally.");
            actions.add("Monitor for symptoms of fungal diseases, especially in dense " + cropName + " crop.");
        } else {
            actions.add("Maintain current irrigation schedule; avoid sudden heavy watering.");
            actions.add("If hot and windy days are expected, be ready to irrigate a bit earlier than usual.");
        }

        // Crop-specific hints (simple, but feels “real-time” to user)
        String cropLower = cropName.toLowerCase();
        if (cropLower.contains("paddy") || cropLower.contains("rice")) {
            if (veryDry || dry) {
                actions.add("For paddy, avoid cracks in soil; shallow flooding or moist puddled soil is ideal.");
            } else if (wet || veryWet) {
                actions.add("Ensure water is not stagnant for too many days to avoid root rot and pest build-up.");
            }
        } else if (cropLower.contains("ragi") || cropLower.contains("maize") || cropLower.contains("millet")) {
            if (veryDry || dry) {
                actions.add("For millets/maize, protect critical stages like flowering and grain setting from stress.");
            }
        } else if (cropLower.contains("cotton")) {
            if (veryWet || wet) {
                actions.add("In cotton, prolonged waterlogging can increase boll rot risk; improve drainage.");
            }
        } else if (cropLower.contains("tomato") || cropLower.contains("vegetable")) {
            actions.add("For vegetables, avoid sudden heavy irrigation after a long dry spell to reduce cracking.");
        }

        // Days-since-rain based extra hints
        if (daysSinceRain >= 10) {
            actions.add("It has not rained for " + daysSinceRain + " days; monitor cracks, leaf rolling and early wilting.");
        } else if (daysSinceRain == 0) {
            actions.add("Rain was received today; reduce or skip irrigation for the next day unless soil is very light.");
        }

        advice.setActions(actions);

        // ---------- 5. Irrigation strategy text ----------
        String irrigationAdvice;

        if (veryDry) {
            irrigationAdvice =
                    "Give a light to moderate irrigation within the next day. " +
                    "Avoid flooding the field in one go; two smaller irrigations are safer for the roots.";
        } else if (dry) {
            irrigationAdvice =
                    "Plan a normal irrigation in the next 1–2 days. " +
                    "Adjust volume slightly higher if the soil is sandy or the crop is at flowering stage.";
        } else if (veryWet || wet) {
            irrigationAdvice =
                    "Do not irrigate now. Let excess water drain or dry naturally. " +
                    "Irrigate again only when the top 3–5 cm soil starts to dry and plants show mild stress.";
        } else {
            irrigationAdvice =
                    "Maintain your current irrigation interval. " +
                    "Re-check moisture after 2–3 days or sooner if there is a heat wave or strong winds.";
        }

        advice.setIrrigationAdvice(irrigationAdvice);

        // ---------- 6. Fertilizer strategy text ----------
        String fertilizerAdvice;

        if (veryDry) {
            fertilizerAdvice =
                    "Avoid applying full dose of granular fertilizers on very dry soil. " +
                    "Either irrigate first and then fertilize, or apply a split dose after light irrigation.";
        } else if (dry) {
            fertilizerAdvice =
                    "You can apply a split dose of nitrogen after a light irrigation, " +
                    "so that nutrients move into the root zone without being lost.";
        } else if (veryWet || wet) {
            fertilizerAdvice =
                    "Postpone nitrogen application until soil moisture comes down. " +
                    "Heavy fertilizer use on wet or waterlogged soil can lead to leaching and gaseous losses.";
        } else {
            fertilizerAdvice =
                    "Maintain planned fertilizer schedule. " +
                    "Use smaller, more frequent doses rather than one heavy application to improve uptake.";
        }

        advice.setFertilizerAdvice(fertilizerAdvice);

        return advice;
    }
}
