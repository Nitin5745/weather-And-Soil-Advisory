document.addEventListener("DOMContentLoaded", () => {
    const dateEl = document.getElementById("current-date");
    if (dateEl) {
        const now = new Date();
        dateEl.textContent = now.toLocaleString(undefined, {
            weekday: "short",
            day: "2-digit",
            month: "short",
            year: "numeric",
            hour: "2-digit",
            minute: "2-digit"
        });
    }

    const weatherForm = document.getElementById("weather-form");
    const weatherOutput = document.getElementById("weather-output");
    const soilForm = document.getElementById("soil-form");
    const soilOutput = document.getElementById("soil-output");

    // WEATHER FORM
    weatherForm?.addEventListener("submit", async (e) => {
        e.preventDefault();
        const locationInput = document.getElementById("location-input");
        const location = locationInput ? locationInput.value.trim() : "";
        if (!location) {
            showToast("error", "Please enter a location.");
            return;
        }

        if (weatherOutput) {
            weatherOutput.innerHTML =
                "<p class='text-xs text-slate-400 mt-1'>Fetching forecast…</p>";
        }

        try {
            const res = await fetch(`/api/weather?location=${encodeURIComponent(location)}`);

            if (!res.ok) {
                let errorMsg = "Unable to fetch forecast. Please enter a valid location.";
                try {
                    const error = await res.json();
                    if (error && error.error) {
                        errorMsg = error.error;
                    }
                } catch (_) {
                    // ignore JSON parse issues
                }
                showToast("error", errorMsg);
                if (weatherOutput) {
                    weatherOutput.innerHTML = "";
                }
                return;
            }

            const data = await res.json();
            renderForecast(data, weatherOutput);
        } catch (err) {
            console.error(err);
            showToast("error", "Network error while fetching forecast.");
            if (weatherOutput) {
                weatherOutput.innerHTML =
                    "<p class='text-xs text-red-400 mt-1'>Unable to fetch forecast. Check backend is running.</p>";
            }
        }
    });

    // SOIL FORM
    soilForm?.addEventListener("submit", async (e) => {
        e.preventDefault();
        const soilTypeEl = document.getElementById("soil-type");
        const moistureEl = document.getElementById("moisture");
        const cropEl = document.getElementById("crop");
        const daysSinceRainEl = document.getElementById("days-since-rain");

        const soilType = soilTypeEl ? soilTypeEl.value : "";
        const moisture = Number(moistureEl?.value || 0);
        const crop = (cropEl?.value || "").trim();
        const daysSinceRain = Number(daysSinceRainEl?.value || 0);

        if (soilOutput) {
            soilOutput.innerHTML =
                "<p class='text-xs text-slate-400 mt-1'>Analysing soil and weather context…</p>";
        }

        try {
            const res = await fetch("/api/soil-advice", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ soilType, moisture, crop, daysSinceRain })
            });

            if (!res.ok) {
                let errorMsg = "Unable to generate advisory. Please check your inputs.";
                try {
                    const error = await res.json();
                    if (error && error.error) {
                        errorMsg = error.error;
                    }
                } catch (_) {
                    // ignore JSON parse issues
                }
                showToast("error", errorMsg);
                if (soilOutput) {
                    soilOutput.innerHTML = "";
                }
                return;
            }

            const advice = await res.json();
            renderSoilAdvice(advice, soilOutput, crop);
        } catch (err) {
            console.error(err);
            showToast("error", "Network error while generating advisory.");
            if (soilOutput) {
                soilOutput.innerHTML =
                    "<p class='text-xs text-red-400 mt-1'>Unable to generate advisory. Check backend is running.</p>";
            }
        }
    });
});

// Tailwind-only forecast renderer
function renderForecast(data, container) {
    if (!container) return;

    if (!data || !Array.isArray(data.forecast) || data.forecast.length === 0) {
        container.innerHTML =
            "<p class='text-xs text-slate-400 mt-1'>No forecast data available.</p>";
        return;
    }

    container.innerHTML = "";
    container.className = "mt-3 grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3";

    data.forecast.forEach((day, index) => {
        const rainClass =
            day.rainChance > 70
                ? "border-red-500 text-red-200 bg-red-950/40"
                : day.rainChance > 40
                ? "border-amber-400 text-amber-100 bg-amber-950/40"
                : "border-sky-500 text-sky-100 bg-sky-950/40";

        const card = document.createElement("article");
        card.className =
            "rounded-xl border border-slate-800 bg-slate-900/60 p-3 flex flex-col gap-1 text-sm";

        card.innerHTML = `
            <div class="flex justify-between items-center">
                <div class="font-semibold text-slate-50">${formatDate(day.date)}</div>
                <span class="text-[11px] text-slate-400">Day ${index + 1}</span>
            </div>
            <div class="text-sm text-slate-100">
                ${day.minTemp.toFixed(1)}°C – ${day.maxTemp.toFixed(1)}°C
            </div>
            <div class="text-xs text-slate-400">
                ${escapeHtml(day.condition)}
            </div>
            <div class="mt-1 inline-flex items-center gap-1 rounded-full border px-2 py-1 text-[11px] ${rainClass}">
                <span>☂</span>
                <span>${day.rainChance}% rain</span>
            </div>
        `;
        container.appendChild(card);
    });
}

// Tailwind-only soil advisory renderer
function renderSoilAdvice(advice, container, crop) {
    if (!container) return;

    const riskLevel = (advice.riskLevel || "").toLowerCase();
    const riskClass =
        riskLevel === "high"
            ? "border-red-500 text-red-200"
            : riskLevel === "moderate"
            ? "border-amber-400 text-amber-100"
            : "border-sky-500 text-sky-100";

    const cropLine = crop
        ? `<p class="text-xs text-slate-300 mt-1"><span class="font-semibold">Crop focus:</span> ${escapeHtml(
              crop
          )}</p>`
        : "";

    const actions = Array.isArray(advice.actions)
        ? advice.actions
              .map(
                  (a) =>
                      `<li class="mb-1">${escapeHtml(a)}</li>`
              )
              .join("")
        : "";

    container.className =
        "mt-3 rounded-xl border border-slate-800 bg-slate-900/60 p-4 text-sm text-slate-100";

    container.innerHTML = `
        <div class="flex items-center justify-between gap-3 mb-2">
            <div>
                <div class="text-[11px] uppercase tracking-[0.18em] text-slate-400">Overall Status</div>
                <div class="text-sm font-semibold">
                    ${advice.message ? escapeHtml(advice.message) : "Advisory generated."}
                </div>
                ${cropLine}
            </div>
            <span class="text-[11px] px-3 py-1 rounded-full border ${riskClass}">
                Risk: ${escapeHtml(advice.riskLevel || "Unknown")}
            </span>
        </div>

        <div class="mt-2">
            <div class="text-[11px] uppercase tracking-[0.18em] text-slate-400 mb-1">
                Recommended Actions
            </div>
            <ul class="list-disc list-inside text-sm text-slate-200">
                ${actions || "<li>No specific actions listed.</li>"}
            </ul>
        </div>

        <div class="mt-3">
            <div class="text-[11px] uppercase tracking-[0.18em] text-slate-400 mb-1">
                Irrigation Strategy
            </div>
            <p class="text-sm text-slate-200">
                ${escapeHtml(advice.irrigationAdvice || "No irrigation advice provided.")}
            </p>
        </div>

        <div class="mt-3">
            <div class="text-[11px] uppercase tracking-[0.18em] text-slate-400 mb-1">
                Fertilizer Strategy
            </div>
            <p class="text-sm text-slate-200">
                ${escapeHtml(advice.fertilizerAdvice || "No fertilizer advice provided.")}
            </p>
        </div>
    `;
}

function formatDate(isoString) {
    const d = new Date(isoString);
    if (isNaN(d.getTime())) return isoString;
    return d.toLocaleDateString(undefined, {
        weekday: "short",
        month: "short",
        day: "numeric"
    });
}

function escapeHtml(str) {
    return String(str)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;");
}

// Toast popup (Tailwind-based)
function showToast(type, message) {
    const root = document.getElementById("toast-root");
    if (!root) return;

    const toast = document.createElement("div");

    const baseClasses =
        "text-xs md:text-sm px-4 py-2 rounded-lg shadow-lg border transition-all duration-300 transform opacity-0 translate-y-2";

    let colorClasses = "";
    if (type === "error") {
        colorClasses = "bg-red-500 border-red-700 text-white";
    } else if (type === "success") {
        colorClasses = "bg-emerald-500 border-emerald-700 text-white";
    } else {
        colorClasses = "bg-sky-500 border-sky-700 text-slate-950";
    }

    toast.className = baseClasses + " " + colorClasses;
    toast.textContent = message;

    root.appendChild(toast);

    // trigger animation
    requestAnimationFrame(() => {
        toast.classList.remove("opacity-0", "translate-y-2");
    });

    // Auto-hide
    setTimeout(() => {
        toast.classList.add("opacity-0", "translate-y-2");
        setTimeout(() => {
            if (root.contains(toast)) {
                root.removeChild(toast);
            }
        }, 250);
    }, 3000);
}
