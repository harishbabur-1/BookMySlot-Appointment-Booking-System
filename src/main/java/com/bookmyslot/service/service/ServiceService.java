package com.bookmyslot.service.service;

import com.bookmyslot.service.dto.ServiceRequest;
import com.bookmyslot.service.dto.ServiceResponse;

import java.util.List;

public interface ServiceService {

    ServiceResponse createService(ServiceRequest request, String providerEmail);

    List<ServiceResponse> getAllServices();

    ServiceResponse getServiceById(Long id);

    ServiceResponse updateService(Long id, ServiceRequest request, String providerEmail);

    void deleteService(Long id, String providerEmail);
}