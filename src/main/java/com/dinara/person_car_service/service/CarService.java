package com.dinara.person_car_service.service;

import com.dinara.person_car_service.dto.CreateCarRequest;
import com.dinara.person_car_service.exception.BadRequestException;
import com.dinara.person_car_service.model.Car;
import com.dinara.person_car_service.model.Person;
import com.dinara.person_car_service.repository.CarRepository;
import com.dinara.person_car_service.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.dinara.person_car_service.service.ServiceUtils.calculateAge;
import static com.dinara.person_car_service.service.ServiceUtils.extractVendor;

@Service
@RequiredArgsConstructor
public class CarService {

    private final CarRepository carRepository;
    private final PersonRepository personRepository;

    @Transactional
    public void createCar(CreateCarRequest request) {
        if (carRepository.existsById(request.getId())) {
            throw new BadRequestException("Car with id " + request.getId() + " already exists");
        }

        extractVendor(request.getModel());

        Person owner = personRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new BadRequestException("Owner with id " + request.getOwnerId() + " does not exist"));

        int age = calculateAge(owner.getBirthdate());
        if (age < 18) {
            throw new BadRequestException("Owner must be at least 18 years old");
        }

        if (request.getHorsepower() <= 0) {
            throw new BadRequestException("horsepower must be > 0");
        }

        Car car = Car.builder()
                .id(request.getId())
                .model(request.getModel())
                .horsepower(request.getHorsepower())
                .owner(owner)
                .build();

        carRepository.save(car);
    }
}
