package com.example.wallet.domain.money;

public enum Currency {
    RUB(2),
    USD(2),
    EUR(2);
    
    private final int minorUnit;
    
    Currency(int minorUnit) {
        this.minorUnit = minorUnit;
    }
    
    public int minorUnit() {
        return minorUnit;
    }
}
