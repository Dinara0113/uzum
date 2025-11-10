package com.dinara.person_car_service.service;

import com.dinara.person_car_service.dto.CreateCarRequest;
import com.dinara.person_car_service.exception.BadRequestException;
import com.dinara.person_car_service.model.Car;
import com.dinara.person_car_service.model.Person;
import com.dinara.person_car_service.repository.CarRepository;
import com.dinara.person_car_service.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.dinara.person_car_service.service.ServiceUtils.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class CarService {

    private final CarRepository carRepository;
    private final PersonRepository personRepository;

    @Transactional
    public void createCar(CreateCarRequest request) {
        log.info("Запрос на создание авто: id={}, модель='{}', мощность={}, ownerId={}",
                request.getId(), request.getModel(), request.getHorsepower(), request.getOwnerId());

        if (carRepository.existsById(request.getId())) {
            log.warn("Попытка создать авто с уже существующим id={}", request.getId());
            throw new BadRequestException("Авто с таким id " + request.getId() + " уже существует");
        }

        log.debug("Проверка формата модели авто: '{}'", request.getModel());
        validateModelFormat(request.getModel());

        Person owner = personRepository.findById(request.getOwnerId())
                .orElseThrow(() -> {
                    log.warn("Владелец с id={} не найден при создании авто", request.getOwnerId());
                    return new BadRequestException("Владелец с таким id " + request.getOwnerId() + " не существует");
                });

        int age = calculateAge(owner.getBirthdate());
        log.debug("Возраст владельца id={} равен {} год(лет)", owner.getId(), age);
        if (age < 18) {
            throw new BadRequestException("Владельцу должно быть не менее 18 лет");
        }

        if (request.getHorsepower() <= 0) {
            log.warn("Передана некорректная мощность двигателя: {}", request.getHorsepower());
            throw new BadRequestException("мощность двигателя должна быть > 0");
        }

        Car car = Car.builder()
                .id(request.getId())
                .model(request.getModel())
                .horsepower(request.getHorsepower())
                .owner(owner)
                .build();

        carRepository.save(car);
        log.info("Авто успешно создано: id={}, модель='{}', ownerId={}",
                car.getId(), car.getModel(), owner.getId());
    }
}
