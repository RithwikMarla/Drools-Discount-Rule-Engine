package com.poc.drools;

public class Order {

    private String id;
    private double total;
    private String couponCode;
    private double discountPercent = 0;
    private boolean invalidCoupon = false;
    private final java.util.List<String> appliedRules = new java.util.ArrayList<>();

    public Order(String id, double total, String couponCode) {
        this.id = id;
        this.total = total;
        this.couponCode = couponCode;
    }

    public String getId() {
        return id;
    }

    public double getTotal() {
        return total;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public void addDiscount(double percent, String ruleName) {
        this.discountPercent += percent;
        this.appliedRules.add(ruleName);
    }

    public double getFinalTotal() {
        double capped = Math.min(discountPercent, 50);
        return total - (total * capped / 100.0);
    }

    public java.util.List<String> getAppliedRules() {
        return appliedRules;
    }

    public void markInvalidCoupon() {
        this.invalidCoupon = true;
    }

    public boolean isInvalidCoupon() {
        return invalidCoupon;
    }

    @Override
    public String toString() {
        return String.format(
                "Order[%s] total=%.2f coupon=%s -> discount=%.0f%% appliedRules=%s finalTotal=%.2f",
                id, total, couponCode, discountPercent, appliedRules, getFinalTotal());
    }
}
