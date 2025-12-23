package com.propertyservice.repository;

import com.propertyservice.entity.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PropertyRepository extends JpaRepository<Property, Long> {


    @Query("""
                SELECT DISTINCT p 
                FROM Property p
                JOIN p.rooms r
                JOIN r.availability ra
                WHERE (
                    LOWER(p.city.name) LIKE LOWER(CONCAT('%', :name, '%')) OR
                    LOWER(p.area.name) LIKE LOWER(CONCAT('%', :name, '%')) OR
                    LOWER(p.state.name) LIKE LOWER(CONCAT('%', :name, '%'))
                )
                AND ra.availableDate = :date
            """)
    List<Property> searchProperty(@Param("name") String name, @Param("date") LocalDate date);
}