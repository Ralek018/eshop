INSERT INTO categories (category_id, name, active, created_at, updated_at)
VALUES
    (1, 'Computer Systems',TRUE,now(),now()),
    (2, 'Components and storage',TRUE, now(), now()),
    (3, 'Peripherals',TRUE, now(), now()),
    (4, 'Mobile phones and tablets',TRUE, now(), now()),
    (5, 'TV, audio and video',TRUE, now(), now()),
    (6, 'Cables',TRUE, now(), now());

INSERT INTO categories (category_id, parent_id, name, spec_type, active, created_at, updated_at)
VALUES
    (7, 3, 'Scanners and Printers', 'NONE', TRUE, now(), now());

INSERT INTO categories (category_id, parent_id, name, spec_type, active, created_at, updated_at)
VALUES
    (nextval('category_seq'),1, 'Desktop PCs', 'DESKTOP_PC', TRUE, now(), now()),
    (nextval('category_seq'),1, 'Laptops', 'LAPTOP', TRUE, now(), now()),
    (nextval('category_seq'),2, 'Processors', 'CPU', TRUE, now(), now()),
    (nextval('category_seq'),2, 'Graphic Cards', 'GPU', TRUE, now(), now()),
    (nextval('category_seq'),2, 'Motherboard', 'MOTHERBOARD', TRUE, now(), now()),
    (nextval('category_seq'),2, 'PC Cases', 'PC_CASE', TRUE, now(), now()),
    (nextval('category_seq'),2, 'Power Supply', 'PSU', TRUE, now(), now()),
    (nextval('category_seq'),2, 'Random Access Memory', 'RAM', TRUE, now(), now()),
    (nextval('category_seq'),2, 'Hard Disk', 'HDD', TRUE, now(), now()),
    (nextval('category_seq'),2, 'SSD', 'SSD', TRUE, now(), now()),
    (nextval('category_seq'),2, 'Fans and Coolers', 'FANS_COOLERS', TRUE, now(), now()),
    (nextval('category_seq'),7, 'Scanners', 'SCANNERS', TRUE, now(), now()),
    (nextval('category_seq'),7, 'Printers', 'PRINTERS', TRUE, now(), now()),
    (nextval('category_seq'),3, 'Monitors', 'MONITOR', TRUE, now(), now()),
    (nextval('category_seq'),3, 'Keyboards', 'KEYBOARD', TRUE, now(), now()),
    (nextval('category_seq'),3, 'Mice', 'MICE', TRUE, now(), now()),
    (nextval('category_seq'),5, 'TVs', 'TV', TRUE, now(), now()),
    (nextval('category_seq'),5, 'Headset', 'HEADSET', TRUE, now(), now()),
    (nextval('category_seq'),5, 'Speakers', 'SPEAKERS', TRUE, now(), now()),
    (nextval('category_seq'),4, 'Mobile Phones', 'MOBILE_PHONE', TRUE, now(), now()),
    (nextval('category_seq'),4, 'Tablets', 'TABLET', TRUE, now(), now()),
    (nextval('category_seq'),6, 'Cables', 'CABLES', TRUE, now(), now());

