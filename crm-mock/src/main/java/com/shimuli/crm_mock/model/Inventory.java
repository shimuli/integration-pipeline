package com.shimuli.crm_mock.model;

public class Inventory {
    private String customerId;
    private String item;
    private int quantity;

    public Inventory() {
    }

    public Inventory(String customerId, String item, int quantity) {
        this.customerId = customerId;
        this.item = item;
        this.quantity = quantity;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getItem() {
        return item;
    }

    public void setItem(String item) {
        this.item = item;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
