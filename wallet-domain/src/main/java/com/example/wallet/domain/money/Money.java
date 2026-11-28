package com.example.wallet.domain.money;

import java.util.Objects;

public final class Money implements Comparable<Money> {
    private final long minorAmount;
    private final Currency currency;
    
    private Money(long minorAmount, Currency currency) {
        this.minorAmount = minorAmount;
        this.currency = Objects.requireNonNull(currency, "Currency cannot be null");
    }
    
    public static Money of(long minorAmount, Currency currency) {
        if (minorAmount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative: " + minorAmount);
        }
        return new Money(minorAmount, currency);
    }
    
    public static Money zero(Currency currency) {
        return new Money(0, currency);
    }
    
    public long minorAmount() {
        return minorAmount;
    }
    
    public Currency currency() {
        return currency;
    }
    
    public Money add(Money other) {
        requireSameCurrency(other);
        return new Money(Math.addExact(this.minorAmount, other.minorAmount), currency);
    }
    
    public Money subtract(Money other) {
        requireSameCurrency(other);
        return new Money(Math.subtractExact(this.minorAmount, other.minorAmount), currency);
    }
    
    public boolean isPositive() {
        return minorAmount > 0;
    }
    
    public boolean isZero() {
        return minorAmount == 0;
    }
    
    public boolean isGreaterThanOrEqualTo(Money other) {
        requireSameCurrency(other);
        return this.minorAmount >= other.minorAmount;
    }
    
    private void requireSameCurrency(Money other) {
        if (this.currency != other.currency) {
            throw new CurrencyMismatchException(this.currency, other.currency);
        }
    }
    
    @Override
    public int compareTo(Money other) {
        requireSameCurrency(other);
        return Long.compare(this.minorAmount, other.minorAmount);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Money money = (Money) o;
        return minorAmount == money.minorAmount && currency == money.currency;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(minorAmount, currency);
    }
    
    @Override
    public String toString() {
        return minorAmount + " " + currency;
    }
}
