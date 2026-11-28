package com.example.wallet.domain.money;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class MoneyTest {
    
    @Test
    void shouldCreateMoney() {
        Money money = Money.of(100_50, Currency.RUB);
        
        assertThat(money.minorAmount()).isEqualTo(100_50);
        assertThat(money.currency()).isEqualTo(Currency.RUB);
    }
    
    @Test
    void shouldRejectNegativeAmount() {
        assertThatThrownBy(() -> Money.of(-1, Currency.RUB))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("cannot be negative");
    }
    
    @Test
    void shouldAddMoney() {
        Money a = Money.of(100_00, Currency.RUB);
        Money b = Money.of(50_50, Currency.RUB);
        
        Money result = a.add(b);
        
        assertThat(result.minorAmount()).isEqualTo(150_50);
    }
    
    @Test
    void shouldSubtractMoney() {
        Money a = Money.of(100_00, Currency.RUB);
        Money b = Money.of(30_25, Currency.RUB);
        
        Money result = a.subtract(b);
        
        assertThat(result.minorAmount()).isEqualTo(69_75);
    }
    
    @Test
    void shouldRejectAddWithDifferentCurrency() {
        Money rub = Money.of(100, Currency.RUB);
        Money usd = Money.of(100, Currency.USD);
        
        assertThatThrownBy(() -> rub.add(usd))
            .isInstanceOf(CurrencyMismatchException.class);
    }
    
    @Test
    void shouldDetectOverflow() {
        Money huge = Money.of(Long.MAX_VALUE, Currency.RUB);
        Money one = Money.of(1, Currency.RUB);
        
        assertThatThrownBy(() -> huge.add(one))
            .isInstanceOf(ArithmeticException.class);
    }
    
    @Test
    void shouldCompareMoney() {
        Money a = Money.of(100, Currency.RUB);
        Money b = Money.of(200, Currency.RUB);
        
        assertThat(a).isLessThan(b);
        assertThat(b).isGreaterThan(a);
        assertThat(a).isEqualByComparingTo(Money.of(100, Currency.RUB));
    }
}
