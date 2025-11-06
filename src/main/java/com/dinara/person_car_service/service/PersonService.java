package com.dinara.person_car_service.service;

import com.dinara.person_car_service.dto.CreatePersonRequest;
import com.dinara.person_car_service.dto.PersonWithCarsResponse;
import com.dinara.person_car_service.exception.BadRequestException;
import com.dinara.person_car_service.exception.NotFoundException;
import com.dinara.person_car_service.model.Car;
import com.dinara.person_car_service.model.Person;
import com.dinara.person_car_service.repository.CarRepository;
import com.dinara.person_car_service.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;
    private final CarRepository carRepository;

    @Transactional
    public void createPerson(CreatePersonRequest request) {
        if (personRepository.existsById(request.getId())) {
            throw new BadRequestException("Person with id " + request.getId() + " already exists");
        }

        if (!request.getBirthdate().isBefore(java.time.LocalDate.now())) {
            throw new BadRequestException("birthdate must be in the past");
        }

        Person person = Person.builder()
                .id(request.getId())
                .name(request.getName())
                .birthdate(request.getBirthdate())
                .build();

        personRepository.save(person);
    }

    @Transactional(readOnly = true)
    public PersonWithCarsResponse getPersonWithCars(Long personId) {
        Person person = personRepository.findById(personId)
                .orElseThrow(() -> new NotFoundException("Person with id " + personId + " not found"));

        List<Car> cars = carRepository.findAllByOwnerId(personId);

        List<PersonWithCarsResponse.CarItem> carItems = cars.stream()
                .map(car -> new PersonWithCarsResponse.CarItem(
                        car.getId(),
                        car.getModel(),
                        car.getHorsepower(),
                        car.getOwner().getId()
                ))
                .toList();

        return new PersonWithCarsResponse(
                person.getId(),
                person.getName(),
                person.getBirthdate(),
                carItems
        );
    }
}
