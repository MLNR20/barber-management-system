-- Keeps a copy of the customers exactly as they were before this change
CREATE TABLE customer_before_v3 AS SELECT * FROM customer;

-- Customer: GUID id
ALTER TABLE customer ADD COLUMN new_id UUID NOT NULL DEFAULT gen_random_uuid();
ALTER TABLE customer DROP COLUMN id;
ALTER TABLE customer RENAME COLUMN new_id TO id;
ALTER TABLE customer ADD PRIMARY KEY (id);

-- Customer: split the name at the first space
ALTER TABLE customer ADD COLUMN first_name VARCHAR(100);
ALTER TABLE customer ADD COLUMN last_name VARCHAR(100);
UPDATE customer SET
    first_name = split_part(btrim(name), ' ', 1),
    last_name  = btrim(substr(btrim(name), length(split_part(btrim(name), ' ', 1)) + 1));
ALTER TABLE customer ALTER COLUMN first_name SET NOT NULL;
ALTER TABLE customer ALTER COLUMN last_name SET NOT NULL;
ALTER TABLE customer DROP COLUMN name;

-- Customer: unique phone number. A repeated number stays on the oldest customer only.
ALTER TABLE customer RENAME COLUMN phone TO phone_number;
UPDATE customer SET phone_number = NULLIF(btrim(phone_number), '');
UPDATE customer c SET phone_number = NULL
FROM (SELECT id, row_number() OVER (PARTITION BY phone_number ORDER BY created_at, id) AS n
      FROM customer WHERE phone_number IS NOT NULL) d
WHERE c.id = d.id AND d.n > 1;
ALTER TABLE customer ADD CONSTRAINT customer_phone_number_key UNIQUE (phone_number);

-- Customer: new fields
ALTER TABLE customer ADD COLUMN email VARCHAR(254);
ALTER TABLE customer ADD CONSTRAINT customer_email_key UNIQUE (email);
ALTER TABLE customer ADD COLUMN date_created DATE;
ALTER TABLE customer ADD COLUMN date_updated DATE;
ALTER TABLE customer ADD COLUMN is_active BOOLEAN NOT NULL DEFAULT TRUE;
UPDATE customer SET date_created = COALESCE(created_at::date, CURRENT_DATE);
UPDATE customer SET date_updated = date_created;
ALTER TABLE customer ALTER COLUMN date_created SET NOT NULL;
ALTER TABLE customer ALTER COLUMN date_updated SET NOT NULL;
ALTER TABLE customer DROP COLUMN created_at;

-- Barber: GUID id
ALTER TABLE barber ADD COLUMN new_id UUID NOT NULL DEFAULT gen_random_uuid();
ALTER TABLE barber DROP COLUMN id;
ALTER TABLE barber RENAME COLUMN new_id TO id;
ALTER TABLE barber ADD PRIMARY KEY (id);
