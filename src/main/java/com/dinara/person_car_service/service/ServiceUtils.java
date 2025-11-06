package com.dinara.person_car_service.service;

import com.dinara.person_car_service.exception.BadRequestException;

import java.time.LocalDate;
import java.time.Period;

public final class ServiceUtils {

    private ServiceUtils() {
    }

    public static int calculateAge(LocalDate birthdate) {
        return Period.between(birthdate, LocalDate.now()).getYears();
    }

    public static String extractVendor(String model) {
        if (model == null) {
            throw new BadRequestException("модель не должна быть нулевой");
        }
        int idx = model.indexOf('-');
        if (idx <= 0 || idx >= model.length() - 1) {
            throw new BadRequestException("модель должна быть в формате вендор-модель");
        }
        String vendor = model.substring(0, idx).trim();
        String modelName = model.substring(idx + 1).trim();

        if (vendor.isEmpty() || modelName.isEmpty()) {
            throw new BadRequestException("детали поставщика и модели не должны быть пустыми");
        }
        if (vendor.contains("-")) {
            throw new BadRequestException("часть вендора не должна содержать '-'");
        }
        return vendor;
    }
}
