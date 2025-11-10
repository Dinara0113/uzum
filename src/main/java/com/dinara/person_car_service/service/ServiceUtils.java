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

    public static void validateModelFormat(String model) {
        if (model == null) {
            throw new BadRequestException("модель не должна быть нулевой");
        }

        int idx = model.indexOf('-');
        if (idx <= 0 || idx >= model.length() - 1) {
            throw new BadRequestException("модель должна быть в формате vendor-model, например BMW-X5");
        }

        String vendor = model.substring(0, idx).trim();
        String modelName = model.substring(idx + 1).trim();

        if (vendor.isEmpty() || modelName.isEmpty()) {
            throw new BadRequestException("части vendor и model не должны быть пустыми");
        }
        if (vendor.contains("-")) {
            throw new BadRequestException("часть vendor не должна содержать '-'");
        }
    }

    public static String extractVendor(String model) {
        int idx = model.indexOf('-');
        return model.substring(0, idx).trim();
    }
}
