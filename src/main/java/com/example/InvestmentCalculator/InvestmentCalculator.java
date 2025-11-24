package com.example.InvestmentCalculator;

public class InvestmentCalculator {


    public double calculateFutureValue(double principal, double rate, int compoundingPeriods, double years) {


        if (compoundingPeriods <= 0) {
            throw new IllegalArgumentException("Кількість нарахувань на рік має бути більшою за нуль.");
        }


        double base = 1.0 + (rate / compoundingPeriods);


        double exponent = compoundingPeriods * years;


        double futureValue = principal * Math.pow(base, exponent);


        return Math.round(futureValue * 100.0) / 100.0;
    }
}