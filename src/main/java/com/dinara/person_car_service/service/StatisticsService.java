package com.dinara.person_car_service.service;

import com.dinara.person_car_service.dto.StatisticsResponse;
import com.dinara.person_car_service.repository.CarRepository;
import com.dinara.person_car_service.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final PersonRepository personRepository;
    private final CarRepository carRepository;

    @Transactional(readOnly = true)
    public StatisticsResponse getStatistics() {
        log.info("Запрошена статистика по людям и автомобилям");

        long personCount = personRepository.count();
        long carCount = carRepository.count();
        long uniqueVendorCount = carRepository.countDistinctVendors();

        log.debug("Текущее количество людей в БД: {}", personCount);
        log.debug("Текущее количество автомобилей в БД: {}", carCount);
        log.debug("Количество уникальных производителей автомобилей: {}", uniqueVendorCount);

        return new StatisticsResponse(personCount, carCount, uniqueVendorCount);

    }
}
