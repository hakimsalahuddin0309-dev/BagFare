package com.example.bagfare;

import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;

/**
 * Unit tests for BagFare excess baggage fee calculations.
 */
public class BagFareCalculatorTest {

    @Test
    public void test1_economyAboveAllowance() {
        MainActivity.CalculationResult result = MainActivity.calculateFee(
                new BigDecimal("25"), false, new BigDecimal("15"));

        assertEquals("5", MainActivity.formatWeight(result.excessWeight));
        assertEquals("75.00", MainActivity.formatCurrency(result.excessCharge));
        assertEquals("81.00", MainActivity.formatCurrency(result.totalPayable));
    }

    @Test
    public void test2_economyBelowAllowance() {
        MainActivity.CalculationResult result = MainActivity.calculateFee(
                new BigDecimal("18"), false, new BigDecimal("15"));

        assertEquals("0", MainActivity.formatWeight(result.excessWeight));
        assertEquals("0.00", MainActivity.formatCurrency(result.excessCharge));
        assertEquals("0.00", MainActivity.formatCurrency(result.totalPayable));
    }

    @Test
    public void test3_businessAboveAllowance() {
        MainActivity.CalculationResult result = MainActivity.calculateFee(
                new BigDecimal("55"), true, new BigDecimal("12"));

        assertEquals("15", MainActivity.formatWeight(result.excessWeight));
        assertEquals("180.00", MainActivity.formatCurrency(result.excessCharge));
        assertEquals("194.40", MainActivity.formatCurrency(result.totalPayable));
    }

    @Test
    public void test4_businessDecimalWeight() {
        MainActivity.CalculationResult result = MainActivity.calculateFee(
                new BigDecimal("42.5"), true, new BigDecimal("12"));

        assertEquals("2.5", MainActivity.formatWeight(result.excessWeight));
        assertEquals("30.00", MainActivity.formatCurrency(result.excessCharge));
        assertEquals("32.40", MainActivity.formatCurrency(result.totalPayable));
    }

    @Test
    public void testExactFreeAllowance() {
        MainActivity.CalculationResult economyExact = MainActivity.calculateFee(
                new BigDecimal("20"), false, new BigDecimal("15"));
        assertEquals("0", MainActivity.formatWeight(economyExact.excessWeight));
        assertEquals("0.00", MainActivity.formatCurrency(economyExact.totalPayable));

        MainActivity.CalculationResult businessExact = MainActivity.calculateFee(
                new BigDecimal("40"), true, new BigDecimal("15"));
        assertEquals("0", MainActivity.formatWeight(businessExact.excessWeight));
        assertEquals("0.00", MainActivity.formatCurrency(businessExact.totalPayable));
    }

    @Test
    public void testSwitchingBetweenEconomyAndBusiness() {
        BigDecimal weight = new BigDecimal("30");
        BigDecimal rate = new BigDecimal("10");

        MainActivity.CalculationResult economy = MainActivity.calculateFee(weight, false, rate);
        assertEquals("10", MainActivity.formatWeight(economy.excessWeight));
        assertEquals("108.00", MainActivity.formatCurrency(economy.totalPayable));

        MainActivity.CalculationResult business = MainActivity.calculateFee(weight, true, rate);
        assertEquals("0", MainActivity.formatWeight(business.excessWeight));
        assertEquals("0.00", MainActivity.formatCurrency(business.totalPayable));
    }
}
