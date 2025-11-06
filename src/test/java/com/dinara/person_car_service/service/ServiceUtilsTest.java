package com.dinara.person_car_service.service;

import com.dinara.person_car_service.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ServiceUtilsTest {

    @Test
    void calculateAge_shouldReturnCorrectAge() {

        LocalDate birthdate = LocalDate.now().minusYears(25);


        int age = ServiceUtils.calculateAge(birthdate);


        assertEquals(25, age);
    }

    @Test
    void extractVendor_whenValidModel_shouldReturnVendor() {

        String model = "BMW-X5";


        String vendor = ServiceUtils.extractVendor(model);


        assertEquals("BMW", vendor);
    }

    @Test
    void extractVendor_whenHasSpaces_shouldTrimAndReturnVendor() {

        String model = "  Audi   -   A6  ";


        String vendor = ServiceUtils.extractVendor(model);


        assertEquals("Audi", vendor);
    }

    @Test
    void extractVendor_whenNull_shouldThrowBadRequest() {
        assertThrows(BadRequestException.class,
                () -> ServiceUtils.extractVendor(null));
    }

    @Test
    void extractVendor_whenNoDash_shouldThrowBadRequest() {
        assertThrows(BadRequestException.class,
                () -> ServiceUtils.extractVendor("BMWX5"));
    }



    @Test
    void extractVendor_whenVendorOrModelEmpty_shouldThrowBadRequest() {

        assertThrows(BadRequestException.class,
                () -> ServiceUtils.extractVendor("-X5"));


        assertThrows(BadRequestException.class,
                () -> ServiceUtils.extractVendor("BMW-"));
    }
}
