package com.poc.drools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiscountRulesTest {

    private final RuleEngineService ruleEngine = new RuleEngineService();

    @Test
    void goldCustomerGetsLoyaltyDiscount() {
        Order order = new Order("T-1", 499.00, "NONE");
        ruleEngine.evaluate(order, new Customer("Alice", Customer.Tier.GOLD));

        assertEquals(10, order.getDiscountPercent());
        assertTrue(order.getAppliedRules().contains("Gold customer loyalty discount"));
    }

    @Test
    void silverCustomerGetsLoyaltyDiscount() {
        Order order = new Order("T-2", 499.00, "NONE");
        ruleEngine.evaluate(order, new Customer("Bob", Customer.Tier.SILVER));

        assertEquals(5, order.getDiscountPercent());
    }

    @Test
    void regularCustomerBelowThresholdGetsNoDiscount() {
        Order order = new Order("T-3", 499.00, "NONE");
        int rulesFired = ruleEngine.evaluate(order, new Customer("Dave", Customer.Tier.REGULAR));

        assertEquals(0, rulesFired);
        assertEquals(0, order.getDiscountPercent());
    }

    @Test
    void bigSpenderBonusAppliesAtFifteenHundred() {
        Order order = new Order("T-4", 1500.00, "NONE");
        ruleEngine.evaluate(order, new Customer("Dave", Customer.Tier.REGULAR));

        assertEquals(5, order.getDiscountPercent());
        assertTrue(order.getAppliedRules().contains("Big spender bonus"));
    }

    @Test
    void couponAndLoyaltyDiscountsStack() {
        Order order = new Order("T-5", 649.00, "SAVE15");
        ruleEngine.evaluate(order, new Customer("Bob", Customer.Tier.SILVER));

        // Silver (5) + coupon (15) = 20
        assertEquals(20, order.getDiscountPercent());
        assertEquals(519.20, order.getFinalTotal(), 0.001);
    }

    @Test
    void goldBigSpenderWithCouponCombinesAllThree() {
        Order order = new Order("T-6", 2999.00, "SAVE15");
        ruleEngine.evaluate(order, new Customer("Alice", Customer.Tier.GOLD));

        // Gold (10) + big spender (5) + coupon (15) = 30
        assertEquals(30, order.getDiscountPercent());
    }

    @Test
    void unrecognizedCouponIsFlaggedInvalid() {
        Order order = new Order("T-8", 499.00, "WRONGCODE");
        ruleEngine.evaluate(order, new Customer("Dave", Customer.Tier.REGULAR));

        assertTrue(order.isInvalidCoupon());
        assertEquals(0, order.getDiscountPercent());
    }

    @Test
    void noCouponIsNotFlaggedInvalid() {
        Order order = new Order("T-9", 499.00, "NONE");
        ruleEngine.evaluate(order, new Customer("Dave", Customer.Tier.REGULAR));

        assertTrue(!order.isInvalidCoupon());
    }
}
