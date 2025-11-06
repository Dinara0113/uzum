package com.dinara.person_car_service.controller;

import com.dinara.person_car_service.dto.CreateCarRequest;
import com.dinara.person_car_service.dto.CreatePersonRequest;
import com.dinara.person_car_service.dto.PersonWithCarsResponse;
import com.dinara.person_car_service.dto.StatisticsResponse;
import com.dinara.person_car_service.service.CarService;
import com.dinara.person_car_service.service.ClearService;
import com.dinara.person_car_service.service.PersonService;
import com.dinara.person_car_service.service.StatisticsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PersonCarController.class)
class PersonCarControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
     PersonService personService;

    @MockBean
    CarService carService;

    @MockBean
    StatisticsService statisticsService;

    @MockBean
    ClearService clearService;

    @Test
    void createPerson_shouldReturnOk() throws Exception {
        CreatePersonRequest request =
                new CreatePersonRequest(1L, "Dinara", LocalDate.of(2000, 1, 1));

        mockMvc.perform(post("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(personService).createPerson(request);
        verifyNoMoreInteractions(personService, carService, statisticsService, clearService);
    }

    @Test
    void createCar_shouldReturnOk() throws Exception {
        CreateCarRequest request =
                new CreateCarRequest(1L, "BMW-X5", 300, 1L);

        mockMvc.perform(post("/car")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(carService).createCar(request);
        verifyNoMoreInteractions(personService, carService, statisticsService, clearService);
    }

    @Test
    void getPersonWithCars_shouldReturnResponse() throws Exception {
        Long personId = 1L;
        PersonWithCarsResponse.CarItem carItem =
                new PersonWithCarsResponse.CarItem(1L, "BMW-X5", 300, personId);
        PersonWithCarsResponse response =
                new PersonWithCarsResponse(personId, "Dinara",
                        LocalDate.of(2000, 1, 1), List.of(carItem));

        when(personService.getPersonWithCars(personId)).thenReturn(response);

        mockMvc.perform(get("/personwithcars")
                        .param("personid", personId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)));

        verify(personService).getPersonWithCars(personId);
        verifyNoMoreInteractions(personService, carService, statisticsService, clearService);
    }

    @Test
    void getStatistics_shouldReturnOk() throws Exception {
        StatisticsResponse stats = new StatisticsResponse(1L, 2L, 1L);
        when(statisticsService.getStatistics()).thenReturn(stats);

        mockMvc.perform(get("/statistics"))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(stats)));

        verify(statisticsService).getStatistics();
        verifyNoMoreInteractions(personService, carService, statisticsService, clearService);
    }

    @Test
    void clearAll_shouldReturnOk() throws Exception {
        mockMvc.perform(get("/clear"))
                .andExpect(status().isOk());

        verify(clearService).clearAll();
        verifyNoMoreInteractions(personService, carService, statisticsService, clearService);
    }
}
