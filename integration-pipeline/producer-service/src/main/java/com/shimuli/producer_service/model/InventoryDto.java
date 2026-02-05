package com.shimuli.producer_service.model;

public class InventoryDto {
    private String customerId;
    private String item;
    private int quantity;

    public InventoryDto() {}

    public String getCustomerId() {
        return customerId;
    }

    public String getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }
}
