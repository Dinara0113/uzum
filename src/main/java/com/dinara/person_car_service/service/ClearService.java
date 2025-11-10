package com.dinara.person_car_service.service;

import com.dinara.person_car_service.repository.CarRepository;
import com.dinara.person_car_service.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClearService {

    private final CarRepository carRepository;
    private final PersonRepository personRepository;

    @Transactional
    public void clearAll() {
        log.warn("Получен запрос на полную очистку данных: все люди и автомобили будут удалены");

        carRepository.deleteAllInBatch();
        log.info("Все автомобили удалены из базы");

        personRepository.deleteAllInBatch();
        log.info("Все люди удалены из базы");

        log.warn("Очистка данных завершена: таблицы людей и автомобилей пустые");

    }
}
