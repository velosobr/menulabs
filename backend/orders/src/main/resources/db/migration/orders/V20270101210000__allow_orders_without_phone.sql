-- The store may register an order of someone who did not give a phone.
ALTER TABLE orders.orders ALTER COLUMN customer_phone DROP NOT NULL;
