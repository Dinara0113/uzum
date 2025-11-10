package com.dinara.person_car_service.repository;

import com.dinara.person_car_service.dto.PersonWithCarsResponse;
import com.dinara.person_car_service.model.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CarRepository extends JpaRepository<Car, Long> {
    @Query("""
        select new com.dinara.person_car_service.dto.PersonWithCarsResponse$CarItem(
            c.id,
            c.model,
            c.horsepower
        )
        from Car c
        where c.owner.id = :ownerId
        """)
    List<PersonWithCarsResponse.CarItem> findCarItemsByOwnerId(@Param("ownerId") Long ownerId);

    @Query(
            value = """
            select count(distinct lower(split_part(c.model, '-', 1)))
            from car c
            where c.model is not null
            """,
            nativeQuery = true
    )
    long countDistinctVendors();
}
