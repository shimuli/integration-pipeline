package com.shimuli.crm_mock.controller;

import com.shimuli.crm_mock.model.Customer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final List<Customer> customers = new CopyOnWriteArrayList<>();

    public CustomerController() {
        customers.add(new Customer("1", "Brian Waluke", "brian@example.com", "KE"));
        customers.add(new Customer("2", "Pauline Miremba", "pauline@example.com", "UG"));
        customers.add(new Customer("3", "Asha Mwinyi", "asha@example.com", "TZ"));
        customers.add(new Customer("4", "Jean Claude Habimana", "jean.claude@example.com", "RW"));
        customers.add(new Customer("5", "Mohamed Elbashir", "mohamed@example.com", "SD"));
    }

    @GetMapping
    public List<Customer> getCustomers() {
        return customers;
    }

    @PostMapping
    public ResponseEntity<Customer> addCustomer(@RequestBody Customer customer) {
        customers.add(customer);
        return ResponseEntity.status(HttpStatus.CREATED).body(customer);
    }
}
