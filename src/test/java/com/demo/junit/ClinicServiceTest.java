package com.demo.junit;

import com.demo.model.MedicalService;
import com.demo.repository.DataStore;
import com.demo.service.ClinicService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class ClinicServiceTest {
    private final DataStore data = DataStore.getInstance();
    private final ClinicService clinic = new ClinicService(data);

    @BeforeEach
    void reset() {
        data.reset();
    }

    @Test
    @DisplayName("TC_JU_06 - Normalize fields and persist new service")
    void createsNormalizedService() {
        MedicalService created = clinic.create(" qa-006 ", " Khám QA ", 100_000, 10, " Nội khoa ");
        assertAll(() -> assertEquals("QA-006", created.getCode()),
                () -> assertEquals("Khám QA", created.getName()),
                () -> assertEquals("Nội khoa", created.getDepartment()),
                () -> assertSame(created, clinic.findById(created.getId())),
                () -> assertEquals(6, clinic.findAll().size()));
    }

    @ParameterizedTest(name = "TC_JU_07 [{index}] quota={0}")
    @CsvSource({"-1,false", "0,true", "1,true", "199,true", "200,true", "201,false"})
    void validatesDailyQuota(int quota, boolean allowed) {
        if (allowed) {
            assertEquals(quota, clinic.create("QA-006", "Khám QA", 100_000, quota, "Nội khoa").getQuota());
        } else {
            assertThrows(IllegalArgumentException.class,
                    () -> clinic.create("QA-006", "Khám QA", 100_000, quota, "Nội khoa"));
            assertEquals(5, clinic.findAll().size());
        }
    }

    @ParameterizedTest(name = "TC_JU_08 [{index}] fee={0}")
    @CsvSource({"-1,false", "0,false", "1,true", "49999999,true", "50000000,true", "50000001,false"})
    void validatesServiceFee(double fee, boolean allowed) {
        if (allowed) {
            assertEquals(fee, clinic.create("QA-006", "Khám QA", fee, 10, "Nội khoa").getFee());
        } else {
            assertThrows(IllegalArgumentException.class,
                    () -> clinic.create("QA-006", "Khám QA", fee, 10, "Nội khoa"));
            assertEquals(5, clinic.findAll().size());
        }
    }

}
