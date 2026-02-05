package com.shimuli.producer_service.service;

import com.shimuli.producer_service.client.Crm;
import com.shimuli.producer_service.model.CustomerDto;
import com.shimuli.producer_service.model.InventoryDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
public class CustomerProducer {
    @Value("${crm.url}")
    private String crmBaseUrl;
    @Value("${topics.customer}")
    private String topic;
    @Value("${topics.inventory}")
    private String inventoryTopic;

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    private static final Logger log = LoggerFactory.getLogger(CustomerProducer.class);
    private final Crm crmClient;


    public CustomerProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper, Crm crmClient) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.crmClient = crmClient;
    }

    @Retryable(
            value = RuntimeException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000)
    )
    public List<CustomerDto> fetchCustomersFromCrm() {
        log.info("Attempting to fetch customers from CRM...");
        return crmClient.fetchCustomers(crmBaseUrl);
    }


    @Recover
    public List<CustomerDto> recover(RuntimeException ex) {
        log.error("CRM fetch failed after retries. Executing recovery.", ex);
        return List.of();
    }


    @Retryable(
            value = { ResourceAccessException.class, KafkaException.class },
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    public void publishCustomers() {

        List<CustomerDto> customers = crmClient.fetchCustomers(crmBaseUrl);

        customers.forEach(customer -> {
            try {
                String json = objectMapper.writeValueAsString(customer);
                kafkaTemplate.send(topic, customer.getId(), json);
            } catch (Exception e) {
                throw new RuntimeException("JSON serialization failed", e);
            }
        });
    }


    @Retryable(
            value = RuntimeException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000)
    )
    public List<InventoryDto> fetchInventoryFromCrm() {
        log.info("Attempting to fetch inventory from CRM...");
        return crmClient.fetchInventory(crmBaseUrl);
    }

    @Recover
    public List<InventoryDto> recoverInventory(RuntimeException ex) {
        log.error("Inventory fetch failed after retries. Executing recovery.", ex);
        return List.of();
    }


    @Retryable(
            value = { ResourceAccessException.class, KafkaException.class },
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    public void publishInventory() {

        List<InventoryDto> inventoryItems = crmClient.fetchInventory(crmBaseUrl);

        inventoryItems.forEach(item -> {
            try {
                String json = objectMapper.writeValueAsString(item);
                kafkaTemplate.send(
                        inventoryTopic,
                        item.getItem(),
                        json
                );
            } catch (Exception e) {
                throw new RuntimeException("Inventory JSON serialization failed", e);
            }
        });
    }

}
