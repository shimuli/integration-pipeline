package com.shimuli.producer_service.controller;

import com.shimuli.producer_service.model.CustomerDto;
import com.shimuli.producer_service.service.CustomerProducer;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ProducerController {

    private final CustomerProducer service;

    public ProducerController(CustomerProducer service) {
        this.service = service;
    }

    @GetMapping("/produce/customers")
    public String produceCustomers() {
        service.publishCustomers();
        return "Customers published to Kafka";
    }

    @GetMapping("/produce/inventory")
    public String produceInventory() {
        service.publishInventory();
        return "Inventory published to Kafka";
    }
}
