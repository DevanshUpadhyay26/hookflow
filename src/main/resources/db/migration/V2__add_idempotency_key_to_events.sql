ALTER TABLE events
ADD COLUMN idempotency_key VARCHAR(255);

CREATE UNIQUE INDEX uq_events_idempotency_key
ON events (idempotency_key)
WHERE idempotency_key IS NOT NULL;
