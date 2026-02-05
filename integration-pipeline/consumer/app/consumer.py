from confluent_kafka import Consumer
import json
import logging

from app.config import (
    KAFKA_BOOTSTRAP_SERVERS,
    KAFKA_TOPIC_CUSTOMERS,
    KAFKA_TOPIC_INVENTORY,
    KAFKA_CONSUMER_GROUP
)
from app.processor import process_customer, process_inventory

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)


def main():
    consumer = Consumer({
        "bootstrap.servers": KAFKA_BOOTSTRAP_SERVERS,
        "group.id": KAFKA_CONSUMER_GROUP,
        "auto.offset.reset": "earliest"
    })

    consumer.subscribe([
        KAFKA_TOPIC_CUSTOMERS,
        KAFKA_TOPIC_INVENTORY
    ])

    logger.info("Kafka merge consumer running...")

    try:
        while True:
            msg = consumer.poll(1.0)

            if msg is None:
                continue

            if msg.error():
                logger.error(msg.error())
                continue

            payload = json.loads(msg.value().decode("utf-8"))

            if msg.topic() == KAFKA_TOPIC_CUSTOMERS:
                process_customer(payload)

            elif msg.topic() == KAFKA_TOPIC_INVENTORY:
                process_inventory(payload)

    except KeyboardInterrupt:
        pass
    finally:
        consumer.close()


if __name__ == "__main__":
    main()
