USE movie_theater_db;

-- =========================
-- 1. THEATERS
-- =========================
INSERT INTO theaters
(theater_id, theater_name, street_address, city, state, zip_code, phone_number, email, opening_date, status)
VALUES
(1, 'Galaxy Grand Cinema', '1200 Liberty Ave', 'Towson', 'Maryland', '21204', '410-555-1100', 'grand@galaxycinema.com', '2018-06-15', 'Active'),
(2, 'Galaxy Harbor Cinema', '455 Harbor Drive', 'Baltimore', 'Maryland', '21230', '410-555-2200', 'harbor@galaxycinema.com', '2020-09-10', 'Active');

-- =========================
-- 2. DEPARTMENTS
-- =========================
INSERT INTO departments
(department_id, department_name, description)
VALUES
(1, 'Management', 'Oversees theater operations and staff'),
(2, 'Box Office', 'Handles ticket sales and guest entry'),
(3, 'Concessions', 'Handles food and drink sales'),
(4, 'Maintenance', 'Maintains auditoriums and equipment'),
(5, 'Projection', 'Manages projectors and movie presentation');

-- =========================
-- 3. SUPPLIERS / VENDORS
-- =========================
INSERT INTO suppliers_vendors
(supplier_id, supplier_name, contact_name, phone_number, email, street_address, city, state, zip_code)
VALUES
(1, 'Cinema Snack Supply Co.', 'Laura Green', '410-555-3001', 'orders@cinemasnack.com', '88 Snack Lane', 'Baltimore', 'Maryland', '21201'),
(2, 'Fresh Beverage Distributors', 'Mike Adams', '410-555-3002', 'sales@freshbev.com', '44 Soda Street', 'Towson', 'Maryland', '21204'),
(3, 'Theater Equipment Pros', 'Karen Mills', '410-555-3003', 'support@theaterequip.com', '900 Projector Road', 'Columbia', 'Maryland', '21044');

-- =========================
-- 4. DISTRIBUTORS / STUDIOS
-- =========================
INSERT INTO distributors_studios
(distributor_id, distributor_name, contact_name, phone_number, email, headquarters_location)
VALUES
(1, 'Universal Pictures', 'Daniel Price', '800-555-1000', 'licensing@universal.com', 'Universal City, CA'),
(2, 'Warner Bros.', 'Rachel Stone', '800-555-2000', 'distribution@warnerbros.com', 'Burbank, CA'),
(3, 'A24 Films', 'Melissa King', '800-555-3000', 'booking@a24films.com', 'New York, NY');

-- =========================
-- 5. CUSTOMERS
-- =========================
INSERT INTO customers
(customer_id, first_name, last_name, email, phone_number, date_of_birth)
VALUES
(1, 'Tyler', 'Johnson', 'tyler.johnson@email.com', '443-555-0101', '2001-04-12'),
(2, 'Maya', 'Williams', 'maya.williams@email.com', '443-555-0102', '1999-11-03'),
(3, 'Ethan', 'Brown', 'ethan.brown@email.com', '443-555-0103', '2003-07-22'),
(4, 'Sophia', 'Davis', 'sophia.davis@email.com', '443-555-0104', '1998-02-15');

-- =========================
-- 6. PROMOTIONS / DISCOUNTS
-- =========================
INSERT INTO promotions_discounts
(promotion_id, promotion_name, promo_code, description, discount_type, discount_value, start_date, end_date, active_flag)
VALUES
(1, 'Student Night', 'STUDENT15', '15 percent off tickets for students', 'Percentage', 15.00, '2026-01-01', '2026-12-31', TRUE),
(2, 'Family Combo Deal', 'FAMILY8', 'Eight dollars off concession family combo orders', 'Fixed', 8.00, '2026-03-01', '2026-08-31', TRUE),
(3, 'Gold Member Discount', 'GOLD10', '10 percent off for gold members', 'Percentage', 10.00, '2026-01-01', '2026-12-31', TRUE);

-- =========================
-- 7. MOVIE GENRES
-- =========================
INSERT INTO movie_genres
(genre_id, genre_name, description)
VALUES
(1, 'Action', 'Fast-paced movies with action scenes'),
(2, 'Adventure', 'Movies focused on journeys and exploration'),
(3, 'Comedy', 'Movies intended to be funny'),
(4, 'Drama', 'Story-focused serious movies'),
(5, 'Science Fiction', 'Movies involving futuristic or scientific ideas'),
(6, 'Animation', 'Animated movies');

-- =========================
-- 8. MEMBERSHIPS
-- =========================
INSERT INTO memberships
(membership_id, customer_id, membership_type, points_balance, start_date, end_date, status)
VALUES
(1, 1, 'Gold', 450, '2024-02-10', NULL, 'Active'),
(2, 2, 'Silver', 220, '2024-06-21', NULL, 'Active'),
(3, 3, 'Basic', 90, '2025-01-05', NULL, 'Active');

-- =========================
-- 9. EMPLOYEES
-- =========================
INSERT INTO employees
(employee_id, theater_id, department_id, first_name, last_name, job_title, phone_number, email, hire_date, hourly_rate, employment_status)
VALUES
(1, 1, 1, 'Angela', 'Brooks', 'General Manager', '443-555-1001', 'angela.brooks@galaxycinema.com', '2020-04-15', 32.50, 'Active'),
(2, 1, 2, 'Marcus', 'Hill', 'Ticket Clerk', '443-555-1002', 'marcus.hill@galaxycinema.com', '2023-08-20', 16.00, 'Active'),
(3, 1, 3, 'Jasmine', 'Reed', 'Concession Worker', '443-555-1003', 'jasmine.reed@galaxycinema.com', '2024-01-12', 15.50, 'Active'),
(4, 2, 4, 'David', 'Stone', 'Maintenance Technician', '443-555-1004', 'david.stone@galaxycinema.com', '2021-06-09', 21.00, 'Active'),
(5, 2, 5, 'Nina', 'Lopez', 'Projection Specialist', '443-555-1005', 'nina.lopez@galaxycinema.com', '2022-10-03', 24.00, 'Active'),
(6, 2, 1, 'Robert', 'Chen', 'Assistant Manager', '443-555-1006', 'robert.chen@galaxycinema.com', '2021-03-17', 27.00, 'Active');

-- =========================
-- 10. MANAGERS
-- =========================
INSERT INTO managers
(manager_id, employee_id, theater_id, manager_level, start_date, end_date)
VALUES
(1, 1, 1, 'General Manager', '2020-04-15', NULL),
(2, 6, 2, 'Assistant Manager', '2021-03-17', NULL);

-- =========================
-- 11. AUDITORIUMS
-- =========================
INSERT INTO auditoriums
(auditorium_id, theater_id, auditorium_name, seat_capacity, screen_type, audio_system, status)
VALUES
(1, 1, 'Auditorium 1', 80, 'Standard', 'Dolby 5.1', 'Available'),
(2, 1, 'Auditorium 2', 120, 'IMAX', 'Dolby Atmos', 'Available'),
(3, 2, 'Auditorium 1', 90, 'Standard', 'Dolby 5.1', 'Available'),
(4, 2, 'Auditorium 2', 150, '3D', 'Dolby Atmos', 'Available');

-- =========================
-- 12. SEATS
-- =========================
INSERT INTO seats
(seat_id, auditorium_id, seat_row, seat_number, seat_type, is_accessible)
VALUES
(1, 1, 'A', 1, 'Regular', FALSE),
(2, 1, 'A', 2, 'Regular', FALSE),
(3, 1, 'A', 3, 'Regular', FALSE),
(4, 1, 'B', 1, 'Recliner', FALSE),
(5, 1, 'B', 2, 'Recliner', FALSE),
(6, 2, 'A', 1, 'Regular', FALSE),
(7, 2, 'A', 2, 'Regular', FALSE),
(8, 2, 'B', 1, 'Recliner', FALSE),
(9, 3, 'A', 1, 'Regular', FALSE),
(10, 3, 'A', 2, 'Regular', FALSE),
(11, 4, 'A', 1, 'Regular', FALSE),
(12, 4, 'B', 1, 'VIP', FALSE);

-- =========================
-- 13. PROJECTORS
-- =========================
INSERT INTO projectors
(projector_id, auditorium_id, projector_brand, projector_model, serial_number, resolution, install_date, last_service_date, status)
VALUES
(1, 1, 'Sony', 'SRX-R515', 'SONY-1001', '4K', '2021-05-01', '2026-04-15', 'Operational'),
(2, 2, 'Christie', 'CP4420', 'CHR-2001', '4K Laser', '2022-08-10', '2026-04-20', 'Operational'),
(3, 3, 'Barco', 'DP2K-20C', 'BAR-3001', '2K', '2020-11-12', '2026-03-28', 'Maintenance'),
(4, 4, 'NEC', 'NC3541L', 'NEC-4001', '4K Laser', '2023-01-18', '2026-04-10', 'Operational');

-- =========================
-- 14. MOVIES
-- =========================
INSERT INTO movies
(movie_id, distributor_id, title, description, release_date, runtime_minutes, rating, language, country, box_office_budget, status)
VALUES
(1, 1, 'Jurassic World: Dominion', 'Dinosaurs now live alongside humans around the world.', '2022-06-10', 147, 'PG-13', 'English', 'USA', 165000000.00, 'Now Showing'),
(2, 2, 'The Batman', 'Batman investigates corruption and crime in Gotham City.', '2022-03-04', 176, 'PG-13', 'English', 'USA', 185000000.00, 'Now Showing'),
(3, 3, 'Everything Everywhere All at Once', 'A woman is pulled into a multiverse adventure.', '2022-03-25', 139, 'R', 'English', 'USA', 25000000.00, 'Now Showing'),
(4, 1, 'Minions: The Rise of Gru', 'Young Gru teams up with the Minions.', '2022-07-01', 87, 'PG', 'English', 'USA', 80000000.00, 'Now Showing');

-- =========================
-- 15. MOVIE GENRE MAP
-- =========================
INSERT INTO movie_genre_map
(movie_id, genre_id)
VALUES
(1, 1),
(1, 2),
(1, 5),
(2, 1),
(2, 4),
(3, 3),
(3, 4),
(3, 5),
(4, 3),
(4, 6);

-- =========================
-- 16. MOVIE POSTERS
-- =========================
INSERT INTO movie_posters
(poster_id, movie_id, poster_url, poster_type, upload_date)
VALUES
(1, 1, 'posters/jurassic_world.jpg', 'Official', '2026-04-01'),
(2, 2, 'posters/the_batman.jpg', 'Official', '2026-04-01'),
(3, 3, 'posters/everything_everywhere.jpg', 'Official', '2026-04-01'),
(4, 4, 'posters/minions.jpg', 'Official', '2026-04-01');

-- =========================
-- 17. ADVERTISEMENTS
-- =========================
INSERT INTO advertisements
(advertisement_id, theater_id, movie_id, advertiser_name, ad_title, ad_type, start_date, end_date, cost)
VALUES
(1, 1, NULL, 'Tony''s Pizza', 'Local Pizza Pre-Show Ad', 'Video', '2026-04-01', '2026-06-30', 1200.00),
(2, 1, NULL, 'Baltimore Auto Mall', 'Car Dealership Trailer Ad', 'Digital Slide', '2026-05-01', '2026-07-31', 1800.00),
(3, 2, NULL, 'Towson University Bookstore', 'College Student Discount Ad', 'Poster', '2026-03-01', '2026-05-31', 900.00);

-- =========================
-- 18. SHOWTIMES
-- =========================
INSERT INTO showtimes
(showtime_id, movie_id, auditorium_id, show_date, start_time, end_time, format_type, base_ticket_price, available_status)
VALUES
(1, 1, 1, '2026-05-03', '13:00:00', '15:30:00', '2D', 13.50, 'Scheduled'),
(2, 2, 2, '2026-05-03', '16:00:00', '19:00:00', 'IMAX', 14.00, 'Scheduled'),
(3, 3, 3, '2026-05-03', '18:30:00', '21:00:00', '2D', 12.50, 'Scheduled'),
(4, 4, 4, '2026-05-03', '12:00:00', '13:30:00', '3D', 10.50, 'Scheduled');

-- =========================
-- 19. EMPLOYEE SHIFTS
-- =========================
INSERT INTO employee_shifts
(shift_id, employee_id, theater_id, shift_date, start_time, end_time, shift_role)
VALUES
(1, 1, 1, '2026-05-03', '09:00:00', '17:00:00', 'Manager on Duty'),
(2, 2, 1, '2026-05-03', '12:00:00', '20:00:00', 'Box Office'),
(3, 3, 1, '2026-05-03', '13:00:00', '21:00:00', 'Concessions'),
(4, 4, 2, '2026-05-03', '08:00:00', '16:00:00', 'Maintenance'),
(5, 5, 2, '2026-05-03', '14:00:00', '22:00:00', 'Projection'),
(6, 6, 2, '2026-05-03', '15:00:00', '23:00:00', 'Assistant Manager');

-- =========================
-- 20. FOOD / DRINKS
-- =========================
INSERT INTO food_drinks
(food_drink_id, item_name, category, size_option, unit_price, supplier_id, active_flag)
VALUES
(1, 'Popcorn', 'Popcorn', 'Large', 8.50, 1, TRUE),
(2, 'Soda', 'Soda', 'Medium', 5.25, 2, TRUE),
(3, 'Nachos', 'Snack', 'Regular', 7.75, 1, TRUE),
(4, 'Hot Dog', 'Food', 'Regular', 6.50, 1, TRUE),
(5, 'Bottled Water', 'Drink', 'Regular', 3.50, 2, TRUE),
(6, 'Candy Box', 'Candy', 'Regular', 4.25, 1, TRUE);

-- =========================
-- 21. INVENTORY
-- =========================
INSERT INTO inventory
(inventory_id, theater_id, food_drink_id, supplier_id, quantity_on_hand, reorder_level, last_restock_date, unit_cost)
VALUES
(1, 1, 1, 1, 45, 15, '2026-04-25', 2.10),
(2, 1, 2, 2, 20, 8, '2026-04-25', 1.35),
(3, 1, 6, 1, 80, 25, '2026-04-26', 1.20),
(4, 2, 5, 2, 30, 10, '2026-04-27', 0.85),
(5, 2, 3, 1, 25, 8, '2026-04-27', 2.75);

-- =========================
-- 22. MAINTENANCE RECORDS
-- =========================
INSERT INTO maintenance_records
(maintenance_id, theater_id, auditorium_id, projector_id, employee_id, maintenance_date, issue_description, action_taken, maintenance_cost, status)
VALUES
(1, 1, 1, NULL, 4, '2026-04-28', 'Recliner seat motor checked in row B.', 'Motor tested and wiring secured.', 75.00, 'Completed'),
(2, 1, 2, NULL, 4, '2026-04-30', 'Auditorium lights needed replacement.', 'Replaced two overhead bulbs.', 45.00, 'Completed'),
(3, 2, 3, 3, 4, '2026-05-01', 'Projector image alignment issue reported.', 'Projector alignment inspection started.', 120.00, 'In Progress');

-- =========================
-- 23. ONLINE BOOKINGS
-- =========================
INSERT INTO online_bookings
(booking_id, customer_id, showtime_id, promotion_id, booking_datetime, booking_status, total_amount)
VALUES
(1, 1, 1, 3, '2026-05-02 10:15:00', 'Confirmed', 24.30),
(2, 2, 2, 1, '2026-05-02 11:40:00', 'Confirmed', 23.80),
(3, 3, 3, NULL, '2026-05-03 09:20:00', 'Confirmed', 12.50);

-- =========================
-- 24. TICKETS
-- =========================
INSERT INTO tickets
(ticket_id, showtime_id, seat_id, customer_id, booking_id, promotion_id, ticket_price, ticket_status, purchase_datetime)
VALUES
(1, 1, 1, 1, 1, 3, 12.15, 'Valid', '2026-05-02 10:15:00'),
(2, 1, 2, 1, 1, 3, 12.15, 'Valid', '2026-05-02 10:15:00'),
(3, 2, 6, 2, 2, 1, 11.90, 'Valid', '2026-05-02 11:40:00'),
(4, 2, 7, 2, 2, 1, 11.90, 'Valid', '2026-05-02 11:40:00'),
(5, 3, 9, 3, 3, NULL, 12.50, 'Valid', '2026-05-03 09:20:00');

-- =========================
-- 25. CONCESSION ORDERS
-- =========================
INSERT INTO concession_orders
(concession_order_id, customer_id, theater_id, employee_id, promotion_id, order_datetime, total_amount, order_status)
VALUES
(1, 1, 1, 3, 2, '2026-05-03 12:40:00', 13.75, 'Completed'),
(2, 2, 1, 3, NULL, '2026-05-03 15:30:00', 13.00, 'Completed'),
(3, 4, 2, NULL, NULL, '2026-05-03 17:10:00', 7.75, 'Completed');

-- =========================
-- 26. CONCESSION ORDER ITEMS
-- =========================
INSERT INTO concession_order_items
(concession_order_item_id, concession_order_id, food_drink_id, quantity, unit_price, line_total)
VALUES
(1, 1, 1, 1, 8.50, 8.50),
(2, 1, 2, 1, 5.25, 5.25),
(3, 2, 3, 1, 7.75, 7.75),
(4, 2, 2, 1, 5.25, 5.25),
(5, 3, 5, 1, 3.50, 3.50),
(6, 3, 6, 1, 4.25, 4.25);

-- =========================
-- 27. PAYMENTS
-- =========================
INSERT INTO payments
(payment_id, customer_id, booking_id, ticket_id, concession_order_id, payment_date, payment_method, amount, payment_status, transaction_reference)
VALUES
(1, 1, 1, NULL, NULL, '2026-05-02 10:16:00', 'Credit Card', 24.30, 'Paid', 'TXN-BOOK-1001'),
(2, 2, 2, NULL, NULL, '2026-05-02 11:41:00', 'Debit Card', 23.80, 'Paid', 'TXN-BOOK-1002'),
(3, 3, 3, NULL, NULL, '2026-05-03 09:21:00', 'Credit Card', 12.50, 'Paid', 'TXN-BOOK-1003'),
(4, 1, NULL, NULL, 1, '2026-05-03 12:41:00', 'Mobile Pay', 13.75, 'Paid', 'TXN-CON-2001'),
(5, 2, NULL, NULL, 2, '2026-05-03 15:31:00', 'Cash', 13.00, 'Paid', 'TXN-CON-2002'),
(6, 4, NULL, NULL, 3, '2026-05-03 17:11:00', 'Credit Card', 7.75, 'Paid', 'TXN-CON-2003');

USE movie_theater_db;

UPDATE theaters
SET theater_name = 'Starlight Circuit Cinemas - Towson Grand'
WHERE theater_id = 1;

UPDATE theaters
SET theater_name = 'Starlight Circuit Cinemas - Baltimore Harbor'
WHERE theater_id = 2;

-- =====================================================
-- MORE THEATER LOCATIONS
-- =====================================================
INSERT IGNORE INTO theaters
(theater_id, theater_name, street_address, city, state, zip_code, phone_number, email, opening_date, status)
VALUES
(3, 'Starlight Circuit Cinemas - Columbia Center', '7800 Snowden River Pkwy', 'Columbia', 'Maryland', '21045', '410-555-3300', 'columbia@starlightcircuit.com', '2023-04-20', 'Active'),
(4, 'Starlight Circuit Cinemas - Annapolis Bay', '44 Bay Ridge Ave', 'Annapolis', 'Maryland', '21403', '410-555-4400', 'annapolis@starlightcircuit.com', '2024-02-14', 'Active');

-- =====================================================
-- MORE AUDITORIUMS FOR NEW LOCATIONS
-- =====================================================
INSERT IGNORE INTO auditoriums
(auditorium_id, theater_id, auditorium_name, seat_capacity, screen_type, audio_system, status)
VALUES
(5, 3, 'Auditorium 1', 100, 'Standard', 'Dolby 5.1', 'Available'),
(6, 3, 'Auditorium 2', 130, 'Premium Large Format', 'Dolby Atmos', 'Available'),
(7, 4, 'Auditorium 1', 95, 'Standard', 'Dolby 5.1', 'Available'),
(8, 4, 'Auditorium 2', 140, 'IMAX', 'Dolby Atmos', 'Available');

-- =====================================================
-- MORE SEATS
-- Small sample seat set for each auditorium.
-- =====================================================
INSERT IGNORE INTO seats
(seat_id, auditorium_id, seat_row, seat_number, seat_type, is_accessible)
VALUES
(13, 5, 'A', 1, 'Regular', FALSE),
(14, 5, 'A', 2, 'Regular', FALSE),
(15, 5, 'B', 1, 'Recliner', FALSE),
(16, 5, 'B', 2, 'Recliner', FALSE),
(17, 6, 'A', 1, 'Regular', FALSE),
(18, 6, 'A', 2, 'Regular', FALSE),
(19, 6, 'B', 1, 'VIP', FALSE),
(20, 6, 'B', 2, 'VIP', FALSE),
(21, 7, 'A', 1, 'Regular', FALSE),
(22, 7, 'A', 2, 'Regular', FALSE),
(23, 7, 'B', 1, 'Recliner', FALSE),
(24, 7, 'B', 2, 'Recliner', FALSE),
(25, 8, 'A', 1, 'Regular', FALSE),
(26, 8, 'A', 2, 'Regular', FALSE),
(27, 8, 'B', 1, 'VIP', FALSE),
(28, 8, 'B', 2, 'VIP', FALSE),
(29, 1, 'C', 1, 'Regular', FALSE),
(30, 1, 'C', 2, 'Regular', FALSE),
(31, 2, 'C', 1, 'Recliner', FALSE),
(32, 2, 'C', 2, 'Recliner', FALSE),
(33, 3, 'B', 1, 'Regular', FALSE),
(34, 3, 'B', 2, 'Regular', FALSE),
(35, 4, 'C', 1, 'VIP', FALSE),
(36, 4, 'C', 2, 'VIP', FALSE);

-- =====================================================
-- MORE PROJECTORS + PROJECTOR STATUS VARIETY
-- =====================================================
INSERT IGNORE INTO projectors
(projector_id, auditorium_id, projector_brand, projector_model, serial_number, resolution, install_date, last_service_date, status)
VALUES
(5, 5, 'Sony', 'SRX-R320', 'SONY-5001', '4K', '2023-04-22', CURDATE() - INTERVAL 14 DAY, 'Operational'),
(6, 6, 'Christie', 'CP4440', 'CHR-6001', '4K Laser', '2023-04-23', CURDATE() - INTERVAL 2 DAY, 'Operational'),
(7, 7, 'Barco', 'SP4K-15', 'BAR-7001', '4K Laser', '2024-02-15', CURDATE() - INTERVAL 30 DAY, 'Needs Service'),
(8, 8, 'NEC', 'NC3541L', 'NEC-8001', '4K Laser', '2024-02-16', CURDATE() - INTERVAL 5 DAY, 'Operational');

UPDATE projectors SET status = 'Needs Service' WHERE projector_id = 3;
UPDATE projectors SET status = 'Operational' WHERE projector_id IN (1,2,4,5,6,8);

-- =====================================================
-- MORE MOVIES
-- =====================================================
INSERT IGNORE INTO movies
(movie_id, distributor_id, title, description, release_date, runtime_minutes, rating, language, country, box_office_budget, status)
VALUES
(5, 2, 'Dune: Part Two', 'Paul Atreides continues his journey on Arrakis.', '2024-03-01', 166, 'PG-13', 'English', 'USA', 190000000.00, 'Now Showing'),
(6, 1, 'Oppenheimer', 'A historical drama about J. Robert Oppenheimer.', '2023-07-21', 180, 'R', 'English', 'USA', 100000000.00, 'Now Showing'),
(7, 2, 'Barbie', 'Barbie leaves Barbieland and enters the real world.', '2023-07-21', 114, 'PG-13', 'English', 'USA', 145000000.00, 'Now Showing'),
(8, 3, 'Past Lives', 'Two childhood friends reconnect years later.', '2023-06-02', 106, 'PG-13', 'English', 'USA', 12000000.00, 'Now Showing'),
(9, 1, 'Kung Fu Panda 4', 'Po continues his journey as the Dragon Warrior.', '2024-03-08', 94, 'PG', 'English', 'USA', 85000000.00, 'Now Showing'),
(10, 2, 'Godzilla x Kong', 'Two giant legends face a new threat.', '2024-03-29', 115, 'PG-13', 'English', 'USA', 135000000.00, 'Now Showing');

INSERT IGNORE INTO movie_genre_map (movie_id, genre_id)
VALUES
(5, 1), (5, 2), (5, 5),
(6, 4),
(7, 3), (7, 4),
(8, 4),
(9, 3), (9, 6),
(10, 1), (10, 2), (10, 5);

-- =====================================================
-- MORE SHOWTIMES USING CURRENT DATE
-- This makes showtimes relative to the day running the script.
-- =====================================================
INSERT IGNORE INTO showtimes
(showtime_id, movie_id, auditorium_id, show_date, start_time, end_time, format_type, base_ticket_price, available_status)
VALUES
(5, 5, 1, CURDATE(), '14:00:00', '16:50:00', '2D', 13.50, 'Scheduled'),
(6, 6, 2, CURDATE(), '18:00:00', '21:05:00', 'IMAX', 16.50, 'Scheduled'),
(7, 7, 3, CURDATE(), '15:30:00', '17:30:00', '2D', 12.50, 'Scheduled'),
(8, 8, 4, CURDATE(), '19:00:00', '20:50:00', '3D', 14.25, 'Scheduled'),
(9, 9, 5, CURDATE() + INTERVAL 1 DAY, '13:15:00', '14:55:00', '2D', 11.75, 'Scheduled'),
(10, 10, 6, CURDATE() + INTERVAL 1 DAY, '20:00:00', '22:00:00', 'Premium', 15.75, 'Scheduled'),
(11, 5, 7, CURDATE() + INTERVAL 2 DAY, '16:00:00', '18:50:00', '2D', 13.50, 'Scheduled'),
(12, 2, 8, CURDATE() + INTERVAL 2 DAY, '19:30:00', '22:30:00', 'IMAX', 16.00, 'Scheduled'),
(13, 1, 5, CURDATE() + INTERVAL 3 DAY, '12:00:00', '14:30:00', '2D', 12.75, 'Scheduled'),
(14, 4, 7, CURDATE() + INTERVAL 3 DAY, '11:30:00', '13:00:00', '2D', 10.50, 'Scheduled'),
(15, 3, 1, CURDATE() + INTERVAL 4 DAY, '18:45:00', '21:15:00', '2D', 12.50, 'Scheduled'),
(16, 10, 8, CURDATE() + INTERVAL 4 DAY, '21:00:00', '23:00:00', 'IMAX', 16.75, 'Scheduled');

-- =====================================================
-- MANAGER / OPERATIONS DATA
-- =====================================================
INSERT IGNORE INTO employees
(employee_id, theater_id, department_id, first_name, last_name, job_title, phone_number, email, hire_date, hourly_rate, employment_status)
VALUES
(7, 3, 1, 'Carla', 'Nguyen', 'General Manager', '443-555-1007', 'carla.nguyen@starlightcircuit.com', '2023-05-01', 31.00, 'Active'),
(8, 4, 1, 'James', 'Parker', 'General Manager', '443-555-1008', 'james.parker@starlightcircuit.com', '2024-02-20', 30.00, 'Active'),
(9, 3, 5, 'Ari', 'Miller', 'Projection Specialist', '443-555-1009', 'ari.miller@starlightcircuit.com', '2023-06-11', 24.50, 'Active'),
(10, 4, 4, 'Brianna', 'Lee', 'Maintenance Technician', '443-555-1010', 'brianna.lee@starlightcircuit.com', '2024-03-15', 22.00, 'Active');

INSERT IGNORE INTO managers
(manager_id, employee_id, theater_id, manager_level, start_date, end_date)
VALUES
(3, 7, 3, 'General Manager', '2023-05-01', NULL),
(4, 8, 4, 'General Manager', '2024-02-20', NULL);

INSERT IGNORE INTO maintenance_records
(maintenance_id, theater_id, auditorium_id, projector_id, employee_id, maintenance_date, issue_description, action_taken, maintenance_cost, status)
VALUES
(4, 4, 7, 7, 10, CURDATE() - INTERVAL 1 DAY, 'Projector brightness lower than expected.', 'Service ticket opened and replacement bulb requested.', 210.00, 'In Progress'),
(5, 3, 6, 6, 9, CURDATE() - INTERVAL 2 DAY, 'Routine projector inspection.', 'Lens cleaned and firmware checked.', 60.00, 'Completed');


-- =====================================================
-- LOCATION / RESUPPLY / CURRENT SHOWTIME DATA
-- =====================================================
-- 3) Keep all existing showtimes relative to the current date.
UPDATE showtimes
SET show_date = CURDATE() + INTERVAL (showtime_id MOD 7) DAY;

-- 4) Add more current/upcoming showtimes. IDs are high so they will not collide.
INSERT IGNORE INTO showtimes
(showtime_id, movie_id, auditorium_id, show_date, start_time, end_time, format_type, base_ticket_price, available_status)
VALUES
(101, 1, 1, CURDATE(), '12:00:00', '14:20:00', '2D', 12.50, 'Scheduled'),
(102, 2, 1, CURDATE(), '15:00:00', '17:40:00', '2D', 13.00, 'Scheduled'),
(103, 5, 2, CURDATE(), '18:30:00', '21:20:00', 'IMAX', 16.50, 'Scheduled'),
(104, 6, 2, CURDATE() + INTERVAL 1 DAY, '19:00:00', '22:05:00', 'IMAX', 17.00, 'Scheduled'),
(105, 7, 3, CURDATE(), '13:30:00', '15:25:00', '2D', 12.25, 'Scheduled'),
(106, 8, 3, CURDATE() + INTERVAL 1 DAY, '16:20:00', '18:10:00', '2D', 11.75, 'Scheduled'),
(107, 9, 4, CURDATE(), '11:00:00', '12:45:00', '3D', 13.25, 'Scheduled'),
(108, 10, 4, CURDATE() + INTERVAL 2 DAY, '20:30:00', '22:30:00', '3D', 15.50, 'Scheduled'),
(109, 5, 5, CURDATE(), '14:15:00', '17:05:00', '2D', 13.50, 'Scheduled'),
(110, 9, 5, CURDATE() + INTERVAL 1 DAY, '12:45:00', '14:25:00', '2D', 11.50, 'Scheduled'),
(111, 10, 6, CURDATE(), '21:00:00', '23:00:00', 'Premium', 15.75, 'Scheduled'),
(112, 7, 6, CURDATE() + INTERVAL 2 DAY, '18:00:00', '20:00:00', 'Premium', 14.75, 'Scheduled'),
(113, 8, 7, CURDATE(), '13:00:00', '14:50:00', '2D', 11.25, 'Scheduled'),
(114, 6, 7, CURDATE() + INTERVAL 1 DAY, '19:15:00', '22:20:00', '2D', 13.75, 'Scheduled'),
(115, 5, 8, CURDATE(), '16:30:00', '19:20:00', 'IMAX', 16.25, 'Scheduled'),
(116, 10, 8, CURDATE() + INTERVAL 3 DAY, '20:00:00', '22:00:00', 'IMAX', 16.75, 'Scheduled');

-- 5) Make sure existing and future booking totals can be reported by location.
UPDATE online_bookings b
JOIN showtimes s ON b.showtime_id = s.showtime_id
JOIN auditoriums a ON s.auditorium_id = a.auditorium_id
SET b.theater_id = a.theater_id
WHERE b.theater_id IS NULL;

-- 6) Example scheduled resupply records for manager view.
INSERT IGNORE INTO resupply_orders
(resupply_id, theater_id, inventory_id, supplier_id, requested_quantity, request_date, expected_delivery_date, status, notes)
SELECT 1, i.theater_id, i.inventory_id, i.supplier_id, 50, CURDATE(), CURDATE() + INTERVAL 3 DAY, 'Scheduled', 'Restock before weekend rush.'
FROM inventory i
ORDER BY i.inventory_id
LIMIT 1;

INSERT IGNORE INTO resupply_orders
(resupply_id, theater_id, inventory_id, supplier_id, requested_quantity, request_date, expected_delivery_date, status, notes)
SELECT 2, i.theater_id, i.inventory_id, i.supplier_id, 75, CURDATE(), CURDATE() + INTERVAL 5 DAY, 'Scheduled', 'Manager requested concession resupply.'
FROM inventory i
ORDER BY i.inventory_id DESC
LIMIT 1;
