package com.dinara.person_car_service.service;

import com.dinara.person_car_service.dto.CreatePersonRequest;
import com.dinara.person_car_service.dto.PersonWithCarsResponse;
import com.dinara.person_car_service.exception.BadRequestException;
import com.dinara.person_car_service.exception.NotFoundException;
import com.dinara.person_car_service.model.Person;
import com.dinara.person_car_service.repository.CarRepository;
import com.dinara.person_car_service.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PersonServiceTest {

    @Mock
    private PersonRepository personRepository;
    @Mock
    private CarRepository carRepository;
    @InjectMocks
    private PersonService personService;

    private CreatePersonRequest request;
    private Person person;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        person = new Person();
        person.setId(1L);
        person.setName("Dinara");
        person.setBirthdate(LocalDate.of(2000, 1, 1));

        request = new CreatePersonRequest();
        request.setId(1L);
        request.setName("Dinara");
        request.setBirthdate(LocalDate.of(2000, 1, 1));
    }

    @Test
    void createPerson_success() {
        when(personRepository.existsById(1L)).thenReturn(false);

        personService.createPerson(request);

        verify(personRepository).save(any(Person.class));
    }

    @Test
    void createPerson_alreadyExists_throwsException() {
        when(personRepository.existsById(1L)).thenReturn(true);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> personService.createPerson(request));
        assertTrue(ex.getMessage().contains("уже существует"));
    }

    @Test
    void createPerson_birthdateInFuture_throwsException() {
        request.setBirthdate(LocalDate.now().plusDays(1));
        when(personRepository.existsById(1L)).thenReturn(false);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> personService.createPerson(request));
        assertTrue(ex.getMessage().contains("в прошлом"));
    }

    @Test
    void getPersonWithCars_success() {
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));
        List<PersonWithCarsResponse.CarItem> cars = List.of(
                new PersonWithCarsResponse.CarItem(10L, "BMW", 200)
        );
        when(carRepository.findCarItemsByOwnerId(1L)).thenReturn(cars);

        PersonWithCarsResponse response = personService.getPersonWithCars(1L);

        assertEquals(person.getId(), response.getId());
        assertEquals(1, response.getCars().size());
        verify(personRepository).findById(1L);
        verify(carRepository).findCarItemsByOwnerId(1L);
    }

    @Test
    void getPersonWithCars_notFound_throwsException() {
        when(personRepository.findById(1L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> personService.getPersonWithCars(1L));
        assertTrue(ex.getMessage().contains("не найден"));
    }

    @Test
    void getPersonWithCars_noCars_returnsEmptyList() {
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));
        when(carRepository.findCarItemsByOwnerId(1L)).thenReturn(Collections.emptyList());

        PersonWithCarsResponse response = personService.getPersonWithCars(1L);

        assertEquals(0, response.getCars().size());
    }
}
