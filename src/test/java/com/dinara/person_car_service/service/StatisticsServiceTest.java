package com.dinara.person_car_service.service;

import com.dinara.person_car_service.dto.StatisticsResponse;
import com.dinara.person_car_service.model.Car;
import com.dinara.person_car_service.repository.CarRepository;
import com.dinara.person_car_service.repository.PersonRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatisticsServiceTest {

    @Mock
    PersonRepository personRepository;

    @Mock
    CarRepository carRepository;

    @InjectMocks
    StatisticsService statisticsService;

    @Test
    void getStatistics_shouldReturnCountsAndUniqueVendors() {
        long personCount = 5L;
        long carCount = 3L;

        Car car1 = Car.builder()
                .id(1L)
                .model("BMW-X5")
                .horsepower(300)
                .build();

        Car car2 = Car.builder()
                .id(2L)
                .model("bmw-X6")
                .horsepower(320)
                .build();

        Car car3 = Car.builder()
                .id(3L)
                .model("Audi-A6")
                .horsepower(250)
                .build();

        when(personRepository.count()).thenReturn(personCount);
        when(carRepository.count()).thenReturn(carCount);
        when(carRepository.findAll()).thenReturn(List.of(car1, car2, car3));

        StatisticsResponse response = statisticsService.getStatistics();

        assertEquals(personCount, response.getPersoncount());
        assertEquals(carCount, response.getCarcount());
        assertEquals(2L, response.getUniquevendorcount());

        verify(personRepository).count();
        verify(carRepository).count();
        verify(carRepository).findAll();
        verifyNoMoreInteractions(personRepository, carRepository);
    }
}
