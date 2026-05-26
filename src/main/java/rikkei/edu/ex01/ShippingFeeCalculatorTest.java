package rikkei.edu.ex01;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShippingFeeCalculatorTest {

    private final ShippingFeeCalculator calculator = new ShippingFeeCalculator();

    @Test
    void shouldCalculateFee_WhenWeightLessThanOrEqualOneKg_AndDistanceLessThanTenKm() {
        double result = calculator.calculateFee(1.0, 5.0);

        assertThat(result).isEqualTo(50000);
    }

    @Test
    void shouldCalculateFee_WhenWeightGreaterThanOneKgInteger_AndDistanceBetweenTenAndFiftyKm() {
        double result = calculator.calculateFee(3.0, 20.0);

        // Weight fee: 50000 + 2 * 10000 = 70000
        // Distance fee: 20 * 5000 = 100000
        assertThat(result).isEqualTo(170000);
    }

    @Test
    void shouldCalculateFee_WhenWeightIsDecimal_AndDistanceGreaterThanFiftyKm() {
        double result = calculator.calculateFee(1.5, 60.0);

        // Weight fee: 50000 + ceil(0.5) * 10000 = 60000
        // Distance fee: 60 * 4000 = 240000
        assertThat(result).isEqualTo(300000);
    }

    @Test
    void shouldCalculateFee_WhenWeightIsDecimalMoreThanTwoKg_AndDistanceGreaterThanFiftyKm() {
        double result = calculator.calculateFee(2.3, 60.0);

        // Weight fee: 50000 + ceil(1.3) * 10000 = 70000
        // Distance fee: 60 * 4000 = 240000
        assertThat(result).isEqualTo(310000);
    }

    @Test
    void shouldCalculateFee_WhenDistanceIsExactlyTenKm() {
        double result = calculator.calculateFee(1.0, 10.0);

        // Weight fee: 50000
        // Distance fee: 10 * 5000 = 50000
        assertThat(result).isEqualTo(100000);
    }

    @Test
    void shouldCalculateFee_WhenDistanceIsExactlyFiftyKm() {
        double result = calculator.calculateFee(1.0, 50.0);

        // Weight fee: 50000
        // Distance fee: 50 * 4000 = 200000
        assertThat(result).isEqualTo(250000);
    }

    @Test
    void shouldThrowException_WhenWeightIsLessThanOrEqualZero() {
        assertThatThrownBy(() -> calculator.calculateFee(0, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Weight and distance must be positive");
    }

    @Test
    void shouldThrowException_WhenDistanceIsLessThanOrEqualZero() {
        assertThatThrownBy(() -> calculator.calculateFee(1, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Weight and distance must be positive");
    }
}