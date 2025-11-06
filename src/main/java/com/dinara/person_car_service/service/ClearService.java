package com.dinara.person_car_service.service;

import com.dinara.person_car_service.repository.CarRepository;
import com.dinara.person_car_service.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClearService {

    private final CarRepository carRepository;
    private final PersonRepository personRepository;

    @Transactional
    public void clearAll() {
        carRepository.deleteAllInBatch();
        personRepository.deleteAllInBatch();
    }
}
