package com.example.InvestmentCalculator;

public class InputValidator {


    public static boolean isPositiveDouble(String input, boolean strictPositive) {
        if (input == null || input.trim().isEmpty()) {
            return false;
        }
        try {
            double value = Double.parseDouble(input.trim());

            if (value < 0) {
                return false;
            }


            if (strictPositive) {
                return value > 0;
            } else {
                return value >= 0;
            }
        } catch (NumberFormatException e) {

            return false;
        }
    }


    public static boolean isPositiveInteger(String input) {
        if (input == null || input.trim().isEmpty()) {
            return false;
        }
        try {
            int value = Integer.parseInt(input.trim());

            return value > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}