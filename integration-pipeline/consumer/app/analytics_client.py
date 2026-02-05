# app/analytics_client.py

import logging
import time
import requests

from app.config import (
    ANALYTICS_API_URL,
    ANALYTICS_MAX_RETRIES,
    ANALYTICS_RETRY_BACKOFF_SEC
)
from app.dlq_producer import send_to_dlq

logger = logging.getLogger(__name__)


def send_to_analytics(payload: dict):
    for attempt in range(1, ANALYTICS_MAX_RETRIES + 1):
        try:
            logger.info(f"Analytics attempt {attempt} for payload {payload}")

            response = requests.post(
                ANALYTICS_API_URL,
                json=payload,
                timeout=5
            )
            response.raise_for_status()

            logger.info("Successfully sent to analytics")
            return

        except Exception as ex:
            logger.warning(f"Analytics attempt {attempt} failed: {ex}")

            if attempt < ANALYTICS_MAX_RETRIES:
                time.sleep(ANALYTICS_RETRY_BACKOFF_SEC)

    # All retries exhausted → DLQ
    send_to_dlq(payload, "Analytics API failure after retries")
