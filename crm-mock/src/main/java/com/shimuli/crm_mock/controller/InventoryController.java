package com.shimuli.crm_mock.controller;

import com.shimuli.crm_mock.model.Inventory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    @GetMapping
    public List<Inventory> getInventory() {
        return List.of(

                new Inventory("1", "Golden Fry Cooking Oil", 2),
                new Inventory("1", "Brookside Milk", 1),

                new Inventory("2", "Coca Cola 2L", 3),
                new Inventory("2", "Mumias Sugar", 1),

                new Inventory("3", "Jogoo Maize Meal", 4),
                new Inventory("3", "Golden Fry Cooking Oil", 1),

                new Inventory("4", "Brookside Milk", 2),
                new Inventory("4", "Coca Cola 2L", 1),

                new Inventory("5", "Mumias Sugar", 3),
                new Inventory("5", "Jogoo Maize Meal", 2)
        );
    }
}
