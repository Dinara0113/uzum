package com.dinara.person_car_service.controller;

import com.dinara.person_car_service.dto.CreateCarRequest;
import com.dinara.person_car_service.dto.CreatePersonRequest;
import com.dinara.person_car_service.dto.PersonWithCarsResponse;
import com.dinara.person_car_service.dto.StatisticsResponse;
import com.dinara.person_car_service.service.CarService;
import com.dinara.person_car_service.service.ClearService;
import com.dinara.person_car_service.service.PersonService;
import com.dinara.person_car_service.service.StatisticsService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Validated
public class PersonCarController {

    private final PersonService personService;
    private final CarService carService;
    private final StatisticsService statisticsService;
    private final ClearService clearService;

    @PostMapping("/person")
    public ResponseEntity<Void> createPerson(@Valid @RequestBody CreatePersonRequest request) {
        personService.createPerson(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/car")
    public ResponseEntity<Void> createCar(@Valid @RequestBody CreateCarRequest request) {
        carService.createCar(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/personwithcars")
    public ResponseEntity<PersonWithCarsResponse> getPersonWithCars(
            @RequestParam("personid") @NotNull Long personId
    ) {
        PersonWithCarsResponse response = personService.getPersonWithCars(personId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics")
    public ResponseEntity<StatisticsResponse> getStatistics() {
        StatisticsResponse statistics = statisticsService.getStatistics();
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/clear")
    public ResponseEntity<Void> clearAll() {
        clearService.clearAll();
        return ResponseEntity.ok().build();
    }
}
