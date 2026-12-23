package com.laundry.business.catalog;

public enum PricingUnit {
    KG("kg"), ITEM("món");

    private final String label;
    PricingUnit(String label) { this.label = label; }
    public String label() { return label; }
}
