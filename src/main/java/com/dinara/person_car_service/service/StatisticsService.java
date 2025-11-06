package com.dinara.person_car_service.service;

import com.dinara.person_car_service.dto.StatisticsResponse;
import com.dinara.person_car_service.model.Car;
import com.dinara.person_car_service.repository.CarRepository;
import com.dinara.person_car_service.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final PersonRepository personRepository;
    private final CarRepository carRepository;

    @Transactional(readOnly = true)
    public StatisticsResponse getStatistics() {
        long personCount = personRepository.count();
        long carCount = carRepository.count();

        Set<String> uniqueVendors = carRepository.findAll().stream()
                .map(Car::getModel)
                .map(ServiceUtils::extractVendor)
                .map(v -> v.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        long uniqueVendorCount = uniqueVendors.size();

        return new StatisticsResponse(personCount, carCount, uniqueVendorCount);
    }
}
