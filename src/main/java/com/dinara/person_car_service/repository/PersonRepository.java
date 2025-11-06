package com.dinara.person_car_service.repository;

import com.dinara.person_car_service.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonRepository extends JpaRepository<Person, Long> {
}
