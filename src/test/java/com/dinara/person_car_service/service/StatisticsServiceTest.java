package com.dinara.person_car_service.service;

import com.dinara.person_car_service.dto.StatisticsResponse;
import com.dinara.person_car_service.repository.CarRepository;
import com.dinara.person_car_service.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StatisticsServiceTest {

    @Mock
    private PersonRepository personRepository;
    @Mock
    private CarRepository carRepository;
    @InjectMocks
    private StatisticsService statisticsService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getStatistics_returnsCorrectValues() {
        when(personRepository.count()).thenReturn(7L);
        when(carRepository.count()).thenReturn(14L);
        when(carRepository.countDistinctVendors()).thenReturn(5L);

        StatisticsResponse response = statisticsService.getStatistics();

        assertEquals(7L, response.getPersoncount());
        assertEquals(14L, response.getCarcount());
        assertEquals(5L, response.getUniquevendorcount());
        verify(personRepository).count();
        verify(carRepository).count();
        verify(carRepository).countDistinctVendors();
    }

    @Test
    void getStatistics_allZeros() {
        when(personRepository.count()).thenReturn(0L);
        when(carRepository.count()).thenReturn(0L);
        when(carRepository.countDistinctVendors()).thenReturn(0L);

        StatisticsResponse response = statisticsService.getStatistics();

        assertEquals(0L, response.getPersoncount());
        assertEquals(0L, response.getCarcount());
        assertEquals(0L, response.getUniquevendorcount());
    }
}
