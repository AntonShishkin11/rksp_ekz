CREATE TABLE IF NOT EXISTS raw_order_events (
    id SERIAL PRIMARY KEY,
    order_number VARCHAR(255),
    customer_phone VARCHAR(255),
    description TEXT,
    event_date TIMESTAMP
);