# app/merge_store.py

class MergeStore:
    """
    Simple in-memory store to hold customer and inventory data until both are available for merging.
    """

    def __init__(self):
        self.customers = {}
        self.inventory = {}

    def add_customer(self, customer: dict):
        self.customers[customer["id"]] = customer

    def add_inventory(self, inventory: dict):
        self.inventory[inventory["customerId"]] = inventory

    def try_merge(self, customer_id: str):
        customer = self.customers.get(customer_id)
        inventory = self.inventory.get(customer_id)

        if customer and inventory:
            return {
                **customer,
                "inventory": inventory
            }

        return None
