# app/idempotency.py

import logging

logger = logging.getLogger(__name__)

class IdempotencyStore:
    """
    Simple in-memory store to track processed customer IDs for idempotency.
    """

    def __init__(self):
        self._processed_ids = set()

    def is_processed(self, key: str) -> bool:
        return key in self._processed_ids

    def mark_processed(self, key: str):
        self._processed_ids.add(key)
        logger.debug(f"Marked {key} as processed")
