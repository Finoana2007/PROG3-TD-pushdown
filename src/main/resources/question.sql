/*Q1*/
SELECT
    i.id,
    i.customer_name,
    SUM(il.quantity * il.unit_price) AS total
FROM invoice i
         JOIN invoice_line il ON i.id = il.invoice_id
GROUP BY i.id, i.customer_name
ORDER BY i.id;


/*Q2*/
SELECT
    i.id,
    i.customer_name,
    i.status,
    SUM(il.quantity * il.unit_price) AS total
FROM invoice i
         JOIN invoice_line il ON i.id = il.invoice_id
WHERE i.status IN ('CONFIRMED', 'PAID')
GROUP BY i.id, i.customer_name, i.status
ORDER BY i.id;


/*Q3*/
SELECT
    SUM(CASE WHEN i.status = 'PAID' THEN il.quantity * il.unit_price ELSE 0 END) AS total_paid,
    SUM(CASE WHEN i.status = 'CONFIRMED' THEN il.quantity * il.unit_price ELSE 0 END) AS total_confirmed,
    SUM(CASE WHEN i.status = 'DRAFT' THEN il.quantity * il.unit_price ELSE 0 END) AS total_draft
FROM invoice i
         JOIN invoice_line il ON i.id = il.invoice_id;



/*Q4*/
SELECT SUM( (il.quantity * il.unit_price) * CASE WHEN i.status = 'PAID' THEN 1
                CASE WHEN i.status = 'CONFIRMED' THEN 0.5 ELSE
                    CASE WHEN invoice.statut = 'DRAFT' then il.quantity * il.unit_price * 0 else 0 END
END)  a eighted_turnover
FROM invoice i
         JOIN invoice_line il ON i.id = il.invoice_id;


/* Q5-A */
SELECT
    i.id,

    SUM(il.quantity * il.unit_price) AS total_ht,

    SUM(il.quantity * il.unit_price) * (t.rate / 100) AS total_tva,

    SUM(il.quantity * il.unit_price) * (1 + t.rate / 100) AS total_ttc

FROM invoice i
         JOIN invoice_line il ON i.id = il.invoice_id
         CROSS JOIN tax_config t
GROUP BY i.id, t.rate
ORDER BY i.id;


/* Q5-B */
SELECT
    SUM(
            (il.quantity * il.unit_price) *
            (1 + t.rate / 100) *
            CASE
                WHEN i.status = 'PAID' THEN 1
                WHEN i.status = 'CONFIRMED' THEN 0.5
                ELSE 0
                END
    ) AS weighted_turnover_ttc
FROM invoice i
         JOIN invoice_line il ON i.id = il.invoice_id
         CROSS JOIN tax_config t;

