package com.propertyservice.repository;

import com.propertyservice.entity.RoomAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

public interface RoomAvailabilityRepository extends JpaRepository<RoomAvailability, Long> {

    List<RoomAvailability> findByRoomsId(Long roomId);

    @Query("Select ra from RoomAvailability ra where ra.id=:id and ra.availableDate=:date")
    public RoomAvailability getRooms(@Param("id")long id, @Param("date")LocalDate date);
}