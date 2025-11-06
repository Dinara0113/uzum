package com.dinara.person_car_service.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreatePersonRequest {

    @NotNull
    private Long id;

    @NotBlank
    private String name;

    @NotNull
    @Past(message = "birthdate must be in the past")
    @JsonFormat(pattern = "dd.MM.yyyy")
    private LocalDate birthdate;
}
