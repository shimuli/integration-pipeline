# app/config.py
"""
Configuration constants for the Kafka consumer application.
"""


KAFKA_BOOTSTRAP_SERVERS = "localhost:9092"

KAFKA_TOPIC_CUSTOMERS = "customer_data"

KAFKA_TOPIC_INVENTORY = "inventory_data"

KAFKA_CONSUMER_GROUP = "python-merge-consumer"

ANALYTICS_API_URL = "http://localhost:8090/analytics/customers"

ANALYTICS_MAX_RETRIES = 3
ANALYTICS_RETRY_BACKOFF_SEC = 2

KAFKA_TOPIC_DLQ = "analytics_dlq"