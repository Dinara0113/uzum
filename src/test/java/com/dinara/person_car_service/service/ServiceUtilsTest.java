package com.dinara.person_car_service.service;

import com.dinara.person_car_service.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ServiceUtilsTest {

    @Test
    void calculateAge_returnsCorrectValue() {
        LocalDate birthdate = LocalDate.now().minusYears(25).minusDays(1);
        int age = ServiceUtils.calculateAge(birthdate);
        assertEquals(25, age);
    }

    @Test
    void validateModelFormat_validFormat_passes() {
        assertDoesNotThrow(() -> ServiceUtils.validateModelFormat("BMW-X5"));
    }

    @Test
    void validateModelFormat_null_throwsException() {
        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> ServiceUtils.validateModelFormat(null));
        assertTrue(ex.getMessage().contains("не должна быть нулевой"));
    }

    @Test
    void validateModelFormat_missingDash_throwsException() {
        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> ServiceUtils.validateModelFormat("BMWX5"));
        assertTrue(ex.getMessage().contains("в формате vendor-model"));
    }

    @Test
    void validateModelFormat_dashAtEnd_throwsException() {
        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> ServiceUtils.validateModelFormat("BMW-"));
        assertTrue(ex.getMessage().contains("в формате vendor-model"));
    }


    @Test
    void extractVendor_returnsCorrectVendor() {
        String vendor = ServiceUtils.extractVendor("BMW-X5");
        assertEquals("BMW", vendor);
    }
}
