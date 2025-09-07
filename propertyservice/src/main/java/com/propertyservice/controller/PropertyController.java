package com.propertyservice.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.propertyservice.dto.APIResponse;
import com.propertyservice.dto.PropertyDto;
import com.propertyservice.entity.Property;
import com.propertyservice.entity.RoomAvailability;
import com.propertyservice.entity.Rooms;
import com.propertyservice.repository.RoomAvailabilityRepository;
import com.propertyservice.service.PropertyService;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/v1/property")
public class PropertyController {


    @Autowired
    private PropertyService propertyService;

    @Autowired
    private RoomAvailabilityRepository roomAvailabilityRepository;

    private static final org.slf4j.Logger logger = LoggerFactory.getLogger(PropertyController.class);




    @PostMapping(
            value = "/add-property",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<APIResponse> addProperty(
            @RequestParam("property") String propertyJson,
            @RequestParam("files") MultipartFile[] files
    )

    //@RequestParam(value = "files", required = false) MultipartFile[] files)
    {



        // Log the multipart parts
        logger.info("Property JSON: " + propertyJson);
        logger.info("Files array null? {}", files == null);
        logger.info("Number of files uploaded: " + (files != null ? files.length : 0));


        // Parse the property JSON into PropertyDto
        ObjectMapper objectMapper = new ObjectMapper();
        PropertyDto propertyDto = null;
        try {
            propertyDto = objectMapper.readValue(propertyJson, PropertyDto.class);  // Convert JSON string to PropertyDto
        } catch (JsonProcessingException e) {
            logger.error("Error parsing property JSON", e);
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);  // Handle bad JSON

        }

        // Process the property and files
        Property property = propertyService.addProperty(propertyDto, files);
        APIResponse<Property> response = new APIResponse<>();
        response.setMessage("Property Added");
        response.setStatus(201);
        response.setData(property);
        return new ResponseEntity<>(response, HttpStatus.CREATED);

    }

}
