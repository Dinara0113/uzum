package com.dinara.person_car_service.service;

import com.dinara.person_car_service.repository.CarRepository;
import com.dinara.person_car_service.repository.PersonRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

/**
 * Проверка что при вызове clearAll() очищаются обе таблицы
 * через deleteAllInBatch().
 */
@ExtendWith(MockitoExtension.class)
class ClearServiceTest {

    @Mock
    private CarRepository carRepository;

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private ClearService clearService;

    @Test
    void clearAll_shouldDeleteAllCarsAndPersons() {

        clearService.clearAll();


        verify(carRepository, times(1)).deleteAllInBatch();
        verify(personRepository, times(1)).deleteAllInBatch();


        verifyNoMoreInteractions(carRepository, personRepository);
    }
}
