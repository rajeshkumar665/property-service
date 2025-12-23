package com.propertyservice.controller;

import com.propertyservice.dto.APIResponse;
import com.propertyservice.dto.PropertyDto;
import com.propertyservice.entity.Property;
import com.propertyservice.entity.RoomAvailability;
import com.propertyservice.entity.Rooms;
import com.propertyservice.repository.PropertyRepository;
import com.propertyservice.repository.RoomAvailabilityRepository;
import com.propertyservice.service.PropertyService;
import org.apache.kafka.common.requests.ApiError;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/property")
public class PropertyController {

    @Autowired
    private PropertyService propertyService;
    @Autowired
    private PropertyRepository propertyRepository;
    
    @Autowired
    private RoomAvailabilityRepository roomAvailabilityRepository;

    @PostMapping(
            value = "add-property",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<APIResponse> addProperty(
            @RequestParam("property") String propertyJson,
            @RequestParam("files")MultipartFile[] files
            ){
        ObjectMapper objectMapper = new ObjectMapper();
        PropertyDto dto = null;
        try{
            dto = objectMapper.readValue(propertyJson,PropertyDto.class);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        Property property =  propertyService.addProperty(dto,files);

        APIResponse<Property> response = new APIResponse<>();
        response.setMessage("Property added");
        response.setStatus(201);
        response.setData(property);

        return new ResponseEntity<>(response, HttpStatus.CREATED);

    }

    @GetMapping("/search-property")
    public APIResponse searchProperty(
            @RequestParam String name,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        APIResponse response = propertyService.searchProperty(name, date);
        return response;
    }

    @GetMapping("/property-id")
    public APIResponse<PropertyDto>getPropertyById(@RequestParam long id){
        APIResponse<PropertyDto> response = propertyService.findPropertyById(id);
        return response;
    }
    @GetMapping("/room-available-room-id")
    public APIResponse<List<RoomAvailability>> getTotalRoomsAvailable(@RequestParam long id){
        List<RoomAvailability> totalRooms = propertyService.getTotalRoomsAvailable(id);
        APIResponse<List<RoomAvailability>> response = new APIResponse<>();
        response.setMessage("Total rooms");
        response.setStatus(200);
        response.setData(totalRooms);
        return response;
    }
    @GetMapping("/room-id")
    public APIResponse<Rooms> getRoomType(@RequestParam long id){
        Rooms room = propertyService.getRoomById(id);

        APIResponse<Rooms> response = new APIResponse<>();
        response.setMessage("Total rooms");
        response.setStatus(200);
        response.setData(room);
        return response;
    }

    @PutMapping("/updateRoomCount")
    public APIResponse<Boolean> updateRoomCount(@RequestParam long id,@RequestParam LocalDate date){
        APIResponse<Boolean> response = new APIResponse<>();
        RoomAvailability roomAvailability  = roomAvailabilityRepository.getRooms(id, date);
        int count = roomAvailability.getAvailableCount();
        if (count>0){
            roomAvailability.setAvailableCount(count-1);
            roomAvailabilityRepository.save(roomAvailability);
            response.setMessage("updated");
            response.setData(true);
            response.setStatus(200);
            return response;
        }else {
            response.setMessage("not availability ");
            response.setData(false);
            response.setStatus(500);
            return response;
        }
    }

}
