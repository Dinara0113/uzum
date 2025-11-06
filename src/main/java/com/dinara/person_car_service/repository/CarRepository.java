package com.dinara.person_car_service.repository;

import com.dinara.person_car_service.model.Car;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CarRepository extends JpaRepository<Car, Long> {
    List<Car> findAllByOwnerId(Long ownerId);
}
