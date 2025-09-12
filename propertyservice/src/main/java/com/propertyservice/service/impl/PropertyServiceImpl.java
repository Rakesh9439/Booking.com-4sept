package com.propertyservice.service.impl;

import com.propertyservice.dto.EmailRequest;
import com.propertyservice.dto.PropertyDto;
import com.propertyservice.dto.RoomsDto;
import com.propertyservice.entity.*;
import com.propertyservice.repository.*;
import com.propertyservice.service.EmailProducer;
import com.propertyservice.service.PropertyService;
import com.propertyservice.service.S3Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


@Service
public class PropertyServiceImpl implements PropertyService {

    private static final Logger log = LoggerFactory.getLogger(PropertyService.class);

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private StateRepository stateRepository;

    @Autowired
    private AreaRepository areaRepository;

    @Autowired
    private CityRepository cityRepository;

    @Autowired
    private RoomsRepository roomsRepository;

    @Autowired
    private PropertyPhotosRepository propertyPhotosRepository;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private EmailProducer emailProducer;


    @Override
    public Property addProperty(PropertyDto propertyDto, MultipartFile[] file) {


        // Fetch related entities
        City city = cityRepository.findByName(propertyDto.getCity());
        Area area = areaRepository.findByName(propertyDto.getArea());
        State state = stateRepository.findByName(propertyDto.getState());


        // Create and save property
        Property property = new Property();
        property.setName(propertyDto.getName());
        property.setNumberOfBathrooms(propertyDto.getNumberOfBathrooms());
        property.setNumberOfBeds(propertyDto.getNumberOfBeds());
        property.setNumberOfRooms(propertyDto.getNumberOfRooms());
        property.setNumberOfGuestAllowed(propertyDto.getNumberOfGuestAllowed());
        property.setArea(area);
        property.setCity(city);
        property.setState(state);

        Property savedProperty = propertyRepository.save(property);
        log.info("Saved property with ID: {}", savedProperty.getId());

        // Save rooms

        for (RoomsDto roomsDto : propertyDto.getRooms()) {
            Rooms rooms = new Rooms();
            rooms.setProperty(savedProperty);
            rooms.setRoomType(roomsDto.getRoomType());
            rooms.setBasePrice(roomsDto.getBasePrice());
            roomsRepository.save(rooms);
        }


        // Upload files to S3
       List<String> fileUrls = s3Service.uploadFiles(file);

       for (String url:fileUrls){
           PropertyPhotos photos = new PropertyPhotos();
          photos.setUrl(url);
          photos.setProperty(savedProperty);
           propertyPhotosRepository.save(photos);
      }


          emailProducer.sendEmail(new EmailRequest(
                  "webmkumar@gmail.com",
                  "Property Added",
                  "Your property has been successfully added ."
          ));

        return savedProperty;
    }
}
