package com.propertyservice.service;


import com.propertyservice.dto.APIResponse;
import com.propertyservice.dto.PropertyDto;
import com.propertyservice.dto.RoomsDto;
import com.propertyservice.entity.*;
import com.propertyservice.repository.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PropertyService {

    @Autowired
    private PropertyRepository propertyRepository;
    @Autowired
    private AreaRepository areaRepository;
    @Autowired
    private CityRepository cityRepository;
    @Autowired
    private StateRepository stateRepository;
    @Autowired
    private RoomRepository roomsRepository;
    @Autowired
    private RoomAvailabilityRepository roomAvailabilityRepository;
    @Autowired
    private PropertyPhotosRepository propertyPhotosRepository;
    @Autowired
    private S3Service s3Service;


    public Property addProperty(PropertyDto dto, MultipartFile[] files) {

        City city = cityRepository.findByName(dto.getCity());
        Area area = areaRepository.findByName(dto.getArea());
        State state = stateRepository.findByname(dto.getState());

        Property property = new Property();
        property.setName(dto.getName());
        property.setNumberOfBathrooms(dto.getNumberOfBathrooms());
        property.setNumberOfBeds(dto.getNumberOfBeds());
        property.setNumberOfRooms(dto.getNumberOfRooms());
        property.setNumberOfGuestAllowed(dto.getNumberOfGuestAllowed());
        property.setArea(area);
        property.setCity(city);
        property.setState(state);

        // Save property first
        Property savedProperty = propertyRepository.save(property);

        // Save rooms properly
        for (RoomsDto roomsDto : dto.getRooms()) {

            Rooms room = new Rooms();
            room.setProperty(savedProperty);
            room.setRoomType(roomsDto.getRoomType());
            room.setBasePrice(roomsDto.getBasePrice());

            roomsRepository.save(room);
        }


        List<String> fileUrls = s3Service.uploadFiles(files);
        for(String url:fileUrls){
            PropertyPhotos photos = new PropertyPhotos();
            photos.setUrl(url);
            photos.setProperty(savedProperty);
            propertyPhotosRepository.save(photos);
        }


        return savedProperty;

    }

    public APIResponse searchProperty(String name, LocalDate date) {
        List<Property> properties = propertyRepository.searchProperty(name,date);
        APIResponse<List<Property>> response = new APIResponse<>();

        response.setMessage("Search result");
        response.setStatus(200);
        response.setData(properties);

        return response;
    }

    public APIResponse<PropertyDto> findPropertyById(long id) {
        APIResponse<PropertyDto> response = new APIResponse<>();
        PropertyDto dto = new PropertyDto();
        Optional<Property> opProp = propertyRepository.findById(id);
        if(opProp.isPresent()){
            Property property = opProp.get();
            dto.setArea(property.getArea().getName());
            dto.setCity(property.getCity().getName());
            dto.setState(property.getState().getName());
            List<Rooms> rooms = property.getRooms();
            List<RoomsDto> roomsDto = new ArrayList<>();

            for(Rooms room:rooms){
                RoomsDto roomDto = new RoomsDto();
                BeanUtils.copyProperties(room,roomDto);
                roomsDto.add(roomDto);
            }
            dto.setRooms(roomsDto);
            BeanUtils.copyProperties(property, dto);
            response.setMessage("Matching Record");
            response.setStatus(200);
            response.setData(dto);
            return response;
        }
        return null;
    }

    public List<RoomAvailability> getTotalRoomsAvailable(long id) {
        return roomAvailabilityRepository.findByRoomsId(id);
    }

    public Rooms getRoomById(long id) {
        return roomsRepository.findById(id).get();
    }
}
