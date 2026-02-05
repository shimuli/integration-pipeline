package com.shimuli.producer_service.client;

import com.shimuli.producer_service.model.CustomerDto;
import com.shimuli.producer_service.model.InventoryDto;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Component
public class Crm {
    private final RestTemplate restTemplate;

    public Crm(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<CustomerDto> fetchCustomers(String baseUrl) {
        CustomerDto[] response =
                restTemplate.getForObject(baseUrl + "/customers", CustomerDto[].class);

        assert response != null;
        return Arrays.asList(response);
    }

    public List<InventoryDto> fetchInventory(String baseUrl) {
        InventoryDto[] response =
                restTemplate.getForObject(baseUrl + "/inventory", InventoryDto[].class);

        assert response != null;
        return Arrays.asList(response);
    }
}
