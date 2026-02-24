CREATE TABLE IF NOT EXISTS order_event_aggregates (
    created_at DateTime,
    record_count UInt64
) ENGINE = MergeTree()
ORDER BY created_at;