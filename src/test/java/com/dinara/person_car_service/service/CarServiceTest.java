package com.dinara.person_car_service.service;

import com.dinara.person_car_service.dto.CreateCarRequest;
import com.dinara.person_car_service.exception.BadRequestException;
import com.dinara.person_car_service.model.Person;
import com.dinara.person_car_service.repository.CarRepository;
import com.dinara.person_car_service.repository.PersonRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CarServiceTest {

    @Mock
    private CarRepository carRepository;

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private CarService carService;


    private CreateCarRequest buildBaseRequest() {
        CreateCarRequest request = new CreateCarRequest();
        request.setId(1L);
        request.setModel("BMW-X5");
        request.setHorsepower(200);
        request.setOwnerId(10L);
        return request;
    }

    /**
     * Владелец старше 18 лет.
     */
    private Person buildAdultOwner() {
        Person owner = new Person();
        owner.setId(10L);
        owner.setName("Adult Owner");
        owner.setBirthdate(LocalDate.now().minusYears(25));
        return owner;
    }

    @Test
    void createCar_whenCarIdAlreadyExists_shouldThrowBadRequest() {
        CreateCarRequest request = buildBaseRequest();
        when(carRepository.existsById(request.getId())).thenReturn(true);

        assertThrows(BadRequestException.class, () -> carService.createCar(request));

        verify(carRepository, times(1)).existsById(request.getId());
        verify(carRepository, never()).save(any());

        verifyNoInteractions(personRepository);
    }

    @Test
    void createCar_whenOwnerDoesNotExist_shouldThrowBadRequest() {

        CreateCarRequest request = buildBaseRequest();
        when(carRepository.existsById(request.getId())).thenReturn(false);
        when(personRepository.findById(request.getOwnerId())).thenReturn(Optional.empty());


        assertThrows(BadRequestException.class, () -> carService.createCar(request));

        verify(carRepository, times(1)).existsById(request.getId());
        verify(personRepository, times(1)).findById(request.getOwnerId());
        verify(carRepository, never()).save(any());
    }

    @Test
    void createCar_whenOwnerIsYoungerThan18_shouldThrowBadRequest() {

        CreateCarRequest request = buildBaseRequest();

        Person youngOwner = new Person();
        youngOwner.setId(request.getOwnerId());
        youngOwner.setName("Young Owner");
        youngOwner.setBirthdate(LocalDate.now().minusYears(17)); // < 18 лет

        when(carRepository.existsById(request.getId())).thenReturn(false);
        when(personRepository.findById(request.getOwnerId())).thenReturn(Optional.of(youngOwner));


        assertThrows(BadRequestException.class, () -> carService.createCar(request));

        verify(carRepository, times(1)).existsById(request.getId());
        verify(personRepository, times(1)).findById(request.getOwnerId());
        verify(carRepository, never()).save(any());
    }

    @Test
    void createCar_whenHorsepowerIsNotPositive_shouldThrowBadRequest() {

        CreateCarRequest request = buildBaseRequest();
        request.setHorsepower(0);

        Person owner = buildAdultOwner();

        when(carRepository.existsById(request.getId())).thenReturn(false);
        when(personRepository.findById(request.getOwnerId())).thenReturn(Optional.of(owner));


        assertThrows(BadRequestException.class, () -> carService.createCar(request));

        verify(carRepository, times(1)).existsById(request.getId());
        verify(personRepository, times(1)).findById(request.getOwnerId());
        verify(carRepository, never()).save(any());
    }

    @Test
    void createCar_whenModelHasInvalidFormat_shouldThrowBadRequest() {

        CreateCarRequest request = buildBaseRequest();

        request.setModel("BMWX5");


        when(carRepository.existsById(request.getId())).thenReturn(false);


        assertThrows(BadRequestException.class, () -> carService.createCar(request));


        verify(carRepository, times(1)).existsById(request.getId());

        verifyNoInteractions(personRepository);
        verify(carRepository, never()).save(any());
    }

    @Test
    void createCar_whenAllDataIsValid_shouldSaveCar() {

        CreateCarRequest request = buildBaseRequest();
        Person owner = buildAdultOwner();

        when(carRepository.existsById(request.getId())).thenReturn(false);
        when(personRepository.findById(request.getOwnerId())).thenReturn(Optional.of(owner));


        carService.createCar(request);


        verify(carRepository, times(1)).existsById(request.getId());
        verify(personRepository, times(1)).findById(request.getOwnerId());
        verify(carRepository, times(1)).save(argThat(car ->
                car.getId().equals(request.getId())
                        && car.getModel().equals(request.getModel())
                        && car.getHorsepower().equals(request.getHorsepower())
                        && car.getOwner() == owner
        ));
    }
}
