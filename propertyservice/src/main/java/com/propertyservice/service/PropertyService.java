package com.propertyservice.service;

import com.propertyservice.dto.PropertyDto;
import com.propertyservice.entity.Property;
import org.springframework.web.multipart.MultipartFile;

public interface PropertyService {


    Property addProperty(PropertyDto propertyDto, MultipartFile[] file);
}
