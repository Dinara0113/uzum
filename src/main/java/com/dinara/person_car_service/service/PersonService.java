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
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;
    private final CarRepository carRepository;

    @Transactional
    public void createPerson(CreatePersonRequest request) {
        log.info("Запрос на создание человека: id={}, name='{}', birthdate={}",
                request.getId(), request.getName(), request.getBirthdate());

        if (personRepository.existsById(request.getId())) {
            log.warn("Попытка создать человека с уже существующим id={}", request.getId());
            throw new BadRequestException("Человек с таким id " + request.getId() + " уже существует");
        }

        if (!request.getBirthdate().isBefore(java.time.LocalDate.now())) {
            log.warn("Дата рождения не в прошлом: birthdate={} для id={}",
                    request.getBirthdate(), request.getId());
            throw new BadRequestException("дата рождения, должно быть, осталась в прошлом");
        }

        Person person = Person.builder()
                .name(request.getName())
                .birthdate(request.getBirthdate())
                .build();

        personRepository.save(person);
        log.info("Человек успешно сохранен: id={}, name='{}'",
                person.getId(), person.getName());
    }

    @Transactional(readOnly = true)
    public PersonWithCarsResponse getPersonWithCars(Long personId) {
        log.info("Запрос на получение человека с машинами: personId={}", personId);

        Person person = personRepository.findById(personId)
                .orElseThrow(() -> {
                    log.warn("Человек с id={} не найдена", personId);
                   return new NotFoundException("Человек с id " + personId + " не найден");
                });

        List<PersonWithCarsResponse.CarItem> carItems =
                carRepository.findCarItemsByOwnerId(personId);

        log.info("Для personId={} найдено машин: {}", personId, carItems.size());

        return new PersonWithCarsResponse(
                person.getId(),
                person.getName(),
                person.getBirthdate(),
                carItems
        );
    }
}
