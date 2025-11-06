package com.dinara.person_car_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StatisticsResponse {

    private long personcount;
    private long carcount;
    private long uniquevendorcount;
}
