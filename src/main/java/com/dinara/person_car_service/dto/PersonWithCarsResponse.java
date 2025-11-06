package com.dinara.person_car_service.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
public class PersonWithCarsResponse {

    private Long id;
    private String name;

    @JsonFormat(pattern = "dd.MM.yyyy")
    private LocalDate birthdate;

    private List<CarItem> cars;

    @Data
    @AllArgsConstructor
    public static class CarItem {
        private Long id;
        private String model;
        private Integer horsepower;
        private Long ownerId;
    }
}
