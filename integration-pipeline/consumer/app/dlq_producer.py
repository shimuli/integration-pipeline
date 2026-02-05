# app/dlq_producer.py

import json
import logging
from confluent_kafka import Producer
from app.config import KAFKA_BOOTSTRAP_SERVERS, KAFKA_TOPIC_DLQ

logger = logging.getLogger(__name__)

producer = Producer({
    "bootstrap.servers": KAFKA_BOOTSTRAP_SERVERS
})


def send_to_dlq(payload: dict, reason: str):
    message = {
        "reason": reason,
        "payload": payload
    }

    producer.produce(
        KAFKA_TOPIC_DLQ,
        value=json.dumps(message)
    )
    producer.flush()

    logger.error(f"Sent Msg to DLQ: {message}")
