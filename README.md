# Integration Pipeline – Spring Boot + Kafka + Python

## Overview

This project demonstrates a **simple, reliable integration pipeline** using:

* **Spring Boot (Java)** as Kafka producers
* **Python** as Kafka consumers
* **Apache Kafka** as the messaging backbone

Customer and Inventory data are fetched from a mock CRM, published to Kafka, merged downstream, and forwarded to an Analytics service with **retry and DLQ handling**.

---

## 1. How to Run the System

### Prerequisites

* Docker & Docker Compose
* Java 17+
* Python 3.10+

---

### Step 1: Start Kafka (Docker)

```bash
docker compose up -d
```

Verify Kafka is running:

```bash
docker ps
```

---

### Step 2: Start Mock CRM

```bash
cd crm_mock
./mvnw spring-boot:run
```

Verify endpoints:

```http
GET http://localhost:8081/customers
GET http://localhost:8081/inventory
```

---

### Step 3: Start Producer Service (Spring Boot)

```bash
cd producer_service
./mvnw spring-boot:run
```

---

### Step 4: Start Python Consumer

```bash
cd consumer
python -m app.consumer
```

---

### Step 5: Trigger Data Publishing

```http
GET http://localhost:8082/produce/customers
GET http://localhost:8082/produce/inventory
```

---

## 2. Architectural Decisions

### Why Kafka?

* Decouples producers and consumers
* Handles spikes in traffic
* Supports replay and retries
* Enables asynchronous processing

---

### Why Separate Topics?

* `customer_data` → customer stream
* `inventory_data` → inventory stream

This keeps domains independent and easier to scale.

---

### Why Inventory Has No ID?

Inventory represents **current stock per customer and item**.
Identity is the **business key (`customerId + item`)**, so a separate ID is unnecessary.

---

### Why Merge in the Consumer?

* Keeps producers simple
* Allows independent evolution
* Centralizes enrichment logic
* Matches real-world integration patterns

---

## 3. Scalability and Reliability Strategies

### Scalability

* Kafka topics can be partitioned
* Multiple consumers can run in parallel
* Consumers are stateless

### Reliability

* Retries with backoff (producer & consumer)
* Dead Letter Queue (`analytics_dlq`)
* Failures do not stop the pipeline
* Messages are never lost

---

## 4. Spring Boot + Python Integration

Spring Boot:

* Fetches data from CRM
* Publishes JSON messages to Kafka

Python:

* Consumes Kafka messages
* Merges customer and inventory data
* Sends enriched data to Analytics API
* Handles retries and DLQ


## Sample Output

The following screenshots show:
1. Consumer startup
2. Successful customer + inventory merge
3. Retry attempts when analytics is unavailable
4. Message routed to DLQ after retries

![Consumer startup](Sample_Output_Snips/consumer_startup.png)
![Merged record](Sample_Output_Snips/Successful_merge.png)
![Retry attempts](Sample_Output_Snips/Retry_attempts.png)
![DLQ publish](Sample_Output_Snips/DLQ_publish.png)


## Message Flow Diagram

+-----------+
|  Mock CRM |
+-----------+
     |
     |  GET /customers
     |  GET /inventory
     v
+----------------------+
| Spring Boot Producer |
+----------------------+
     |
     |  Publish JSON messages
     |  (Kafka)
     v
+--------------------+
|   Apache Kafka     |
+--------------------+
     |            |
     |            |
     |            |
     v            v
customer_data   inventory_data
     \            /
      \          /
       v        v
+----------------------+
|   Python Consumer    |
+----------------------+
     |
     |  Merge customer + inventory
     |  Retry Analytics API
     v
+----------------------+
|   Analytics API     |
|   (Port 8090)       |
+----------------------+
     |
     |  On failure after retries
     v
+----------------------+
|   analytics_dlq     |
|   (Kafka topic)     |
+----------------------+


**Diagram Summary**

Mock CRM exposes customer and inventory endpoints.

Spring Boot Producer fetches data and publishes it to Kafka.

Kafka decouples producers from consumers using separate topics.

Python Consumer:

Consumes both topics

Merges records using a business key

Sends merged data to Analytics

DLQ captures failed messages after retries.


Kafka enables **language-agnostic integration** between Java and Python services.

