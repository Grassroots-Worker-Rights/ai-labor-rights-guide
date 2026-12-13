package com.angeasla.ai_labor_rights_guide.calc;

import static com.angeasla.ai_labor_rights_guide.calc.CalcConstants.LEAVE_INCREMENT;
import static com.angeasla.ai_labor_rights_guide.calc.CalcConstants.round2;

/**
 * Holiday bonuses (δώρα): Christmas &amp; Easter per Ν.1082/1980 + ΚΥΑ 19040/1981 (ΦΕΚ Β΄742); penal sanctions ΑΝ 690/1945.
 * Every variant adds the mandatory leave-pay increment (×(1 + 1/24)). Verified in CALCULATOR_SPECS.md.
 * Day counts are passed in (the tool/REST layer derives them from the period dates).
 */
public final class BonusCalculators {

    private BonusCalculators() {
    }

    private static final int EASTER_FULL_DAYS = 120;   // 15 daily-wage blocks × 8
    private static final int EASTER_BLOCK = 8;
    private static final double EASTER_MAX_UNITS = 15;
    private static final int XMAS_FULL_DAYS = 238;     // 2/25 per 19 days reaches 25/25 at 237.5 → ≥238 calendar days = full bonus
    private static final int XMAS_BLOCK = 19;
    private static final int ROTATIONAL_BLOCK = 8;     // εκ περιτροπής: 1 daily wage per 8 actual days worked (ΚΥΑ 19040/1981 & ΚΕΠΕΑ)
    private static final double XMAS_MAX_UNITS = 25;

    public record BonusResult(double amount, double base, double units) {
    }

    private static BonusResult withIncrement(double base, double units) {
        return new BonusResult(round2(base * (1 + LEAVE_INCREMENT)), round2(base), round2(units));
    }

    // ---- Easter (period 1 Jan – 30 Apr) ----

    /** Days in the Easter reference period (Jan 1 – Apr 30) for a year — 121 in leap years, else 120. */
    public static int easterPeriodDays(int year) {
        return java.time.Year.isLeap(year) ? 121 : 120;
    }

    /** Salaried, common-year (120-day) period — pass the year for leap-year accuracy. */
    public static BonusResult easterSalaried(double monthlySalary, int workedDays) {
        return easterSalaried(monthlySalary, workedDays, 0);
    }

    /** Salaried: full bonus = ½ monthly salary, prorated by worked days over the Jan 1–Apr 30 period
     *  ({@code year>0} ⇒ leap-aware length; {@code year<=0} ⇒ the common-year 120-day default). */
    public static BonusResult easterSalaried(double monthlySalary, int workedDays, int year) {
        int periodDays = (year > 0) ? easterPeriodDays(year) : EASTER_FULL_DAYS;
        double ratio = Math.min(workedDays / (double) periodDays, 1.0);
        double base = monthlySalary * 0.5 * ratio;
        return withIncrement(base, ratio * EASTER_MAX_UNITS);
    }

    /** Full-time daily-paid (εργατοτεχνίτης): 1 daily wage per 8 calendar days of employment (cap 15 units). */
    public static BonusResult easterDaily(double dailyWage, int calendarDays) {
        double units = Math.min(calendarDays / (double) EASTER_BLOCK, EASTER_MAX_UNITS);
        return withIncrement(dailyWage * units, units);
    }

    /** Rotational / intermittent (εκ περιτροπής): 1 daily wage per 8 actual days worked (cap 15 units, ΚΕΠΕΑ/ΚΥΑ 19040/1981). */
    public static BonusResult easterRotational(double dailyWage, int actualDaysWorked) {
        double units = Math.min(actualDaysWorked / (double) ROTATIONAL_BLOCK, EASTER_MAX_UNITS);
        return withIncrement(dailyWage * units, units);
    }

    /** Hourly / variable (daily schedule): average daily wage × (calendar days / 8) (cap 15 units). */
    public static BonusResult easterHourly(double totalEarnings, int actualDaysWorked, int calendarDays) {
        if (actualDaysWorked <= 0) {
            return new BonusResult(0, 0, 0);
        }
        double avg = totalEarnings / actualDaysWorked;
        double units = Math.min(calendarDays / (double) EASTER_BLOCK, EASTER_MAX_UNITS);
        return withIncrement(avg * units, units);
    }

    // ---- Christmas (period 1 May – 31 Dec) ----

    /** Salaried: full period (≥238 calendar days) → 1 monthly salary; else 2/25 of salary per 19 calendar days. */
    public static BonusResult christmasSalaried(double monthlySalary, int calendarDays) {
        if (calendarDays >= XMAS_FULL_DAYS) {
            return withIncrement(monthlySalary, XMAS_MAX_UNITS);
        }
        double units = Math.min((calendarDays / (double) XMAS_BLOCK) * 2, XMAS_MAX_UNITS);
        double base = Math.min((calendarDays / (double) XMAS_BLOCK) * (monthlySalary * 2.0 / 25.0), monthlySalary);
        return withIncrement(base, units);
    }

    /** Full-time daily-paid (εργατοτεχνίτης): 2 daily wages per 19 calendar days of employment (cap 25 units). */
    public static BonusResult christmasDaily(double dailyWage, int calendarDays) {
        double units = (calendarDays >= XMAS_FULL_DAYS)
                ? XMAS_MAX_UNITS
                : Math.min((calendarDays / (double) XMAS_BLOCK) * 2, XMAS_MAX_UNITS);
        return withIncrement(dailyWage * units, units);
    }

    /** Rotational / intermittent (εκ περιτροπής): 1 daily wage per 8 actual days worked (cap 25 units, ΚΥΑ 19040/1981 & ΚΕΠΕΑ). */
    public static BonusResult christmasRotational(double dailyWage, int actualDaysWorked) {
        double units = Math.min(actualDaysWorked / (double) ROTATIONAL_BLOCK, XMAS_MAX_UNITS);
        return withIncrement(dailyWage * units, units);
    }

    /** Hourly / variable (daily schedule): average daily wage × units (25 if ≥238 calendar days, else 2 per 19 calendar days). */
    public static BonusResult christmasHourly(double totalEarnings, int actualDaysWorked, int calendarDays) {
        if (actualDaysWorked <= 0) {
            return new BonusResult(0, 0, 0);
        }
        double avg = totalEarnings / actualDaysWorked;
        double units = (calendarDays >= XMAS_FULL_DAYS)
                ? XMAS_MAX_UNITS
                : Math.min((calendarDays / (double) XMAS_BLOCK) * 2, XMAS_MAX_UNITS);
        return withIncrement(avg * units, units);
    }
}
