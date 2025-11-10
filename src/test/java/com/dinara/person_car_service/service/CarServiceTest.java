package com.dinara.person_car_service.service;

import com.dinara.person_car_service.dto.CreateCarRequest;
import com.dinara.person_car_service.exception.BadRequestException;
import com.dinara.person_car_service.model.Car;
import com.dinara.person_car_service.model.Person;
import com.dinara.person_car_service.repository.CarRepository;
import com.dinara.person_car_service.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CarServiceTest {

    @Mock
    private CarRepository carRepository;
    @Mock
    private PersonRepository personRepository;
    @InjectMocks
    private CarService carService;

    private CreateCarRequest request;
    private Person owner;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        owner = new Person();
        owner.setId(1L);
        owner.setBirthdate(LocalDate.now().minusYears(25));
        request = new CreateCarRequest();
        request.setId(10L);
        request.setModel("BMW-X5");
        request.setHorsepower(200);
        request.setOwnerId(1L);
    }

    @Test
    void createCar_success() {
        when(carRepository.existsById(10L)).thenReturn(false);
        when(personRepository.findById(1L)).thenReturn(Optional.of(owner));

        carService.createCar(request);

        verify(carRepository).save(any(Car.class));
    }

    @Test
    void createCar_alreadyExists_throwsException() {
        when(carRepository.existsById(10L)).thenReturn(true);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> carService.createCar(request));
        assertTrue(ex.getMessage().contains("уже существует"));
    }

    @Test
    void createCar_ownerNotFound_throwsException() {
        when(carRepository.existsById(10L)).thenReturn(false);
        when(personRepository.findById(1L)).thenReturn(Optional.empty());

        BadRequestException ex = assertThrows(BadRequestException.class, () -> carService.createCar(request));
        assertTrue(ex.getMessage().contains("не существует"));
    }

    @Test
    void createCar_underageOwner_throwsException() {
        owner.setBirthdate(LocalDate.now().minusYears(16));
        when(carRepository.existsById(10L)).thenReturn(false);
        when(personRepository.findById(1L)).thenReturn(Optional.of(owner));

        BadRequestException ex = assertThrows(BadRequestException.class, () -> carService.createCar(request));
        assertTrue(ex.getMessage().contains("не менее 18 лет"));
    }

    @Test
    void createCar_invalidHorsepower_throwsException() {
        when(carRepository.existsById(10L)).thenReturn(false);
        when(personRepository.findById(1L)).thenReturn(Optional.of(owner));
        request.setHorsepower(0);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> carService.createCar(request));
        assertTrue(ex.getMessage().contains("мощность"));
    }

    @Test
    void createCar_invalidModelFormat_throwsException() {
        when(carRepository.existsById(10L)).thenReturn(false);
        when(personRepository.findById(1L)).thenReturn(Optional.of(owner));
        request.setModel("B@MW");

        assertThrows(BadRequestException.class, () -> carService.createCar(request));
    }
}
