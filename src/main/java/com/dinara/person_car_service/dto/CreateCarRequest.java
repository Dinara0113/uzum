package com.dinara.person_car_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateCarRequest {

    @NotNull
    private Long id;

    @NotBlank
    private String model;

    @NotNull
    @Min(1)
    private Integer horsepower;

    @NotNull
    private Long ownerId;
}
