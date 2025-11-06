package com.dinara.person_car_service.service;

import com.dinara.person_car_service.dto.CreatePersonRequest;
import com.dinara.person_car_service.dto.PersonWithCarsResponse;
import com.dinara.person_car_service.exception.BadRequestException;
import com.dinara.person_car_service.exception.NotFoundException;
import com.dinara.person_car_service.model.Car;
import com.dinara.person_car_service.model.Person;
import com.dinara.person_car_service.repository.CarRepository;
import com.dinara.person_car_service.repository.PersonRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersonServiceTest {

    @Mock
    private PersonRepository personRepository;

    @Mock
    private CarRepository carRepository;

    @InjectMocks
    private PersonService personService;



    @Test
    void createPerson_whenValidRequest_shouldSavePerson() {

        CreatePersonRequest request = new CreatePersonRequest();
        request.setId(1L);
        request.setName("Person Name");
        request.setBirthdate(LocalDate.now().minusYears(20));

        when(personRepository.existsById(1L)).thenReturn(false);


        personService.createPerson(request);


        verify(personRepository).existsById(1L);
        verify(personRepository).save(any(Person.class));
        verifyNoMoreInteractions(personRepository);
        verifyNoInteractions(carRepository);
    }

    @Test
    void createPerson_whenIdAlreadyExists_shouldThrowBadRequest() {

        CreatePersonRequest request = new CreatePersonRequest();
        request.setId(1L);
        request.setName("Person Name");
        request.setBirthdate(LocalDate.now().minusYears(20));

        when(personRepository.existsById(1L)).thenReturn(true);


        assertThrows(BadRequestException.class,
                () -> personService.createPerson(request));

        verify(personRepository).existsById(1L);
        verify(personRepository, never()).save(any(Person.class));
        verifyNoInteractions(carRepository);
    }

    @Test
    void createPerson_whenBirthdateNotInPast_shouldThrowBadRequest() {

        CreatePersonRequest request = new CreatePersonRequest();
        request.setId(1L);
        request.setName("Person Name");
        request.setBirthdate(LocalDate.now());

        when(personRepository.existsById(1L)).thenReturn(false);


        assertThrows(BadRequestException.class,
                () -> personService.createPerson(request));

        verify(personRepository).existsById(1L);
        verify(personRepository, never()).save(any(Person.class));
        verifyNoInteractions(carRepository);
    }



    @Test
    void getPersonWithCars_whenPersonExists_shouldReturnPersonAndCars() {

        Long personId = 100L;

        Person person = Person.builder()
                .id(personId)
                .name("Person Name")
                .birthdate(LocalDate.of(2000, 1, 1))
                .build();

        Car car1 = Car.builder()
                .id(1L)
                .model("BMW-X5")
                .horsepower(300)
                .owner(person)
                .build();

        Car car2 = Car.builder()
                .id(2L)
                .model("Audi-A6")
                .horsepower(250)
                .owner(person)
                .build();

        List<Car> cars = Arrays.asList(car1, car2);

        when(personRepository.findById(personId)).thenReturn(Optional.of(person));
        when(carRepository.findAllByOwnerId(personId)).thenReturn(cars);


        PersonWithCarsResponse response = personService.getPersonWithCars(personId);


        assertNotNull(response);
        assertEquals(personId, response.getId());
        assertEquals("Person Name", response.getName());
        assertEquals(person.getBirthdate(), response.getBirthdate());


        assertNotNull(response.getCars());
        assertEquals(2, response.getCars().size());


        PersonWithCarsResponse.CarItem c1 = response.getCars().get(0);
        assertEquals(Long.valueOf(1L), c1.getId());
        assertEquals("BMW-X5", c1.getModel());
        assertEquals(Integer.valueOf(300), c1.getHorsepower());
        assertEquals(personId, c1.getOwnerId());


        PersonWithCarsResponse.CarItem c2 = response.getCars().get(1);
        assertEquals(Long.valueOf(2L), c2.getId());
        assertEquals("Audi-A6", c2.getModel());
        assertEquals(Integer.valueOf(250), c2.getHorsepower());
        assertEquals(personId, c2.getOwnerId());


        verify(personRepository).findById(personId);
        verify(carRepository).findAllByOwnerId(personId);
        verifyNoMoreInteractions(personRepository, carRepository);
    }

    @Test
    void getPersonWithCars_whenPersonHasNoCars_shouldReturnEmptyList() {

        Long personId = 200L;

        Person person = Person.builder()
                .id(personId)
                .name("No Cars Person")
                .birthdate(LocalDate.of(1990, 5, 5))
                .build();

        when(personRepository.findById(personId)).thenReturn(Optional.of(person));
        when(carRepository.findAllByOwnerId(personId)).thenReturn(Collections.emptyList());


        PersonWithCarsResponse response = personService.getPersonWithCars(personId);


        assertNotNull(response);
        assertEquals(personId, response.getId());
        assertEquals("No Cars Person", response.getName());
        assertEquals(person.getBirthdate(), response.getBirthdate());
        assertNotNull(response.getCars());
        assertTrue(response.getCars().isEmpty());

        verify(personRepository).findById(personId);
        verify(carRepository).findAllByOwnerId(personId);
        verifyNoMoreInteractions(personRepository, carRepository);
    }

    @Test
    void getPersonWithCars_whenPersonNotFound_shouldThrowNotFound() {

        Long personId = 300L;
        when(personRepository.findById(personId)).thenReturn(Optional.empty());


        assertThrows(NotFoundException.class,
                () -> personService.getPersonWithCars(personId));

        verify(personRepository).findById(personId);
        verify(carRepository, never()).findAllByOwnerId(anyLong());
        verifyNoMoreInteractions(personRepository);
        verifyNoInteractions(carRepository);
    }
}
