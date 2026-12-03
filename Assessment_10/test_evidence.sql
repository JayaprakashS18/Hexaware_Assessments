USE retail_audit;

-- Test 1: Single row update
UPDATE product_price
SET selling_price = 55000
WHERE product_id = 1;

SELECT * FROM product_price
WHERE product_id = 1;

SELECT * FROM price_audit;


-- Test 2: Multiple row update
UPDATE product_price
SET selling_price =
    CASE product_id
        WHEN 2 THEN 600
        WHEN 3 THEN 1200
        WHEN 4 THEN 11000
    END
WHERE product_id IN (2, 3, 4);

SELECT * FROM product_price;

SELECT * FROM price_audit
ORDER BY audit_id;


-- Test 3: Attempt to sell below cost
UPDATE product_price
SET selling_price = 30000
WHERE product_id = 1;


-- Test 4: Verify rejected update
SELECT * FROM product_price
WHERE product_id = 1;

SELECT * FROM price_audit;


-- Test 5: Display all triggers
SELECT
    TRIGGER_NAME,
    EVENT_MANIPULATION,
    EVENT_OBJECT_TABLE,
    ACTION_TIMING,
    ACTION_STATEMENT
FROM information_schema.TRIGGERS
WHERE TRIGGER_SCHEMA = 'retail_audit';
