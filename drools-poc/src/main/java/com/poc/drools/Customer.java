package com.poc.drools;

public class Customer {

    public enum Tier { REGULAR, SILVER, GOLD }

    private String name;
    private Tier tier;

    public Customer(String name, Tier tier) {
        this.name = name;
        this.tier = tier;
    }

    public String getName() {
        return name;
    }

    public Tier getTier() {
        return tier;
    }

    @Override
    public String toString() {
        return name + " (" + tier + ")";
    }
}
