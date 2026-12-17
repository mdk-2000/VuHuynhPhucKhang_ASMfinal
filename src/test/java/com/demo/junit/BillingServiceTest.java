package com.demo.junit;

import com.demo.service.BillingService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class BillingServiceTest {
    private final BillingService billing = new BillingService();

    @ParameterizedTest(name = "TC_JU_09 [{index}] fee={0}, qty={1}")
    @CsvSource({"-1,1", "0,1", "100000,0", "100000,51"})
    void rejectsInvalidFeeOrQuantity(double fee, int qty) {
        assertThrows(IllegalArgumentException.class, () -> billing.calculateBill(fee, qty, null));
    }

    @ParameterizedTest(name = "TC_JU_10 [{index}] qty={0}")
    @CsvSource({"1,100000", "2,200000", "3,270000", "5,450000", "6,510000", "50,4250000"})
    void appliesCorrectDiscountAtTierBoundaries(int qty, double expected) {
        assertEquals(expected, billing.calculateBill(100_000, qty, null));
    }

    @ParameterizedTest(name = "TC_JU_11 [{index}] fee={0}, qty={1}")
    @CsvSource({"499999,2,999998", "500000,2,800000", "500001,2,800002", "340000,3,918000"})
    void appliesBhytThresholdAfterBulkDiscount(double fee, int qty, double expected) {
        assertEquals(expected, billing.calculateBill(fee, qty, " bhyt20 "),
                "BUG-01: BHYT20 eligibility uses the total after bulk discount");
    }

    @ParameterizedTest(name = "TC_JU_12 [{index}] {0}")
    @CsvSource({"BHYT20,2500000,2000000", "BHYT20,4000000,3400000", "VIPCARE,100000,70000",
            "VIPCARE,5000000,3800000"})
    void appliesInsuranceRateAndItsCap(String code, double fee, double expected) {
        assertEquals(expected, billing.calculateBill(fee, 1, code));
    }

}
