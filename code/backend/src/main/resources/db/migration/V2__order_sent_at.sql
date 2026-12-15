-- When each order reached the kitchen, so the kitchen's tickets can be put back after a restart.
-- Null while the order is not in the kitchen.
alter table orders add column sent_at timestamp(6) with time zone;
