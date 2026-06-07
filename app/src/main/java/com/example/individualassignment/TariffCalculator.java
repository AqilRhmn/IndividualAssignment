package com.example.individualassignment.utils;

public class TariffCalculator {

    public static double calculateTotalCharges(double units) {
        double charges = 0.0;

        if (units <= 200) {
            charges = units * 0.218;
        } else if (units <= 300) {
            charges = (200 * 0.218) + ((units - 200) * 0.334);
        } else if (units <= 600) {
            charges = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        } else if (units <= 1000) {
            charges = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        }
        return charges;
    }

    public static double calculateFinalCost(double totalCharges, double rebatePercent) {
        return totalCharges - (totalCharges * (rebatePercent / 100.0));
    }
}
