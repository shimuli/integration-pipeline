# app/processor.py

import logging
from app.idempotency import IdempotencyStore
from app.merge_store import MergeStore
from app.analytics_client import send_to_analytics

logger = logging.getLogger(__name__)

idempotency_store = IdempotencyStore()
merge_store = MergeStore()


def process_customer(customer: dict):
    customer_id = customer.get("id")

    if not customer_id:
        return

    merge_store.add_customer(customer)

    merged = merge_store.try_merge(customer_id)
    if merged:
        logger.info(f"Merged record ready: {merged}")
        send_to_analytics(merged)
        idempotency_store.mark_processed(customer_id)


def process_inventory(inventory: dict):
    customer_id = inventory.get("customerId")

    if not customer_id:
        return

    merge_store.add_inventory(inventory)

    merged = merge_store.try_merge(customer_id)
    if merged:
        logger.info(f"Merged record ready: {merged}")
        idempotency_store.mark_processed(customer_id)
