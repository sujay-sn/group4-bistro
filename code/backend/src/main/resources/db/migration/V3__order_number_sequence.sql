-- New order numbers come from this sequence, so every copy of the app that
-- shares the database hands out different numbers (ORD-1001, ORD-1002, ...).
-- Numbers already used by stored orders are skipped by the app.
create sequence order_number_seq start with 1001;
