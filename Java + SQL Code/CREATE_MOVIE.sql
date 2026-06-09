DROP DATABASE IF EXISTS movie_theater_db;
CREATE DATABASE movie_theater_db;
USE movie_theater_db;

-- 1. THEATERS
CREATE TABLE theaters
(
    theater_id INT AUTO_INCREMENT PRIMARY KEY,
    theater_name VARCHAR(100) NOT NULL,
    street_address VARCHAR(150) NOT NULL,
    city VARCHAR(60) NOT NULL,
    state VARCHAR(40) NOT NULL,
    zip_code VARCHAR(15) NOT NULL,
    phone_number VARCHAR(20),
    email VARCHAR(100),
    opening_date DATE,
    status VARCHAR(20) DEFAULT 'Active'
) ENGINE=InnoDB;

-- 2. DEPARTMENTS
CREATE TABLE departments
(
    department_id INT AUTO_INCREMENT PRIMARY KEY,
    department_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
) ENGINE=InnoDB;

-- 3. SUPPLIERS / VENDORS
CREATE TABLE suppliers_vendors
(
    supplier_id INT AUTO_INCREMENT PRIMARY KEY,
    supplier_name VARCHAR(120) NOT NULL,
    contact_name VARCHAR(100),
    phone_number VARCHAR(20),
    email VARCHAR(100),
    street_address VARCHAR(150),
    city VARCHAR(60),
    state VARCHAR(40),
    zip_code VARCHAR(15)
) ENGINE=InnoDB;

-- 4. DISTRIBUTORS / STUDIOS
CREATE TABLE distributors_studios
(
    distributor_id INT AUTO_INCREMENT PRIMARY KEY,
    distributor_name VARCHAR(120) NOT NULL,
    contact_name VARCHAR(100),
    phone_number VARCHAR(20),
    email VARCHAR(100),
    headquarters_location VARCHAR(120)
) ENGINE=InnoDB;

-- 5. CUSTOMERS
CREATE TABLE customers
(
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone_number VARCHAR(20),
    date_of_birth DATE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 6. PROMOTIONS / DISCOUNTS
CREATE TABLE promotions_discounts
(
    promotion_id INT AUTO_INCREMENT PRIMARY KEY,
    promotion_name VARCHAR(100) NOT NULL,
    promo_code VARCHAR(40) UNIQUE,
    description VARCHAR(255),
    discount_type VARCHAR(20) NOT NULL,   -- Percentage or Fixed
    discount_value DECIMAL(10,2) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    active_flag BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB;

-- 7. MOVIE GENRES
CREATE TABLE movie_genres
(
    genre_id INT AUTO_INCREMENT PRIMARY KEY,
    genre_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
) ENGINE=InnoDB;

-- 8. MEMBERSHIPS
CREATE TABLE memberships
(
    membership_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    membership_type VARCHAR(50) NOT NULL,
    points_balance INT DEFAULT 0,
    start_date DATE NOT NULL,
    end_date DATE,
    status VARCHAR(20) DEFAULT 'Active',
    CONSTRAINT fk_memberships_customer
        FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- 9. EMPLOYEES
CREATE TABLE employees
(
    employee_id INT AUTO_INCREMENT PRIMARY KEY,
    theater_id INT NOT NULL,
    department_id INT NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    job_title VARCHAR(80) NOT NULL,
    phone_number VARCHAR(20),
    email VARCHAR(100) UNIQUE,
    hire_date DATE NOT NULL,
    hourly_rate DECIMAL(10,2),
    employment_status VARCHAR(20) DEFAULT 'Active',
    CONSTRAINT fk_employees_theater
        FOREIGN KEY (theater_id) REFERENCES theaters(theater_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_employees_department
        FOREIGN KEY (department_id) REFERENCES departments(department_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 10. MANAGERS
CREATE TABLE managers
(
    manager_id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL UNIQUE,
    theater_id INT NOT NULL,
    manager_level VARCHAR(50),
    start_date DATE NOT NULL,
    end_date DATE,
    CONSTRAINT fk_managers_employee
        FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_managers_theater
        FOREIGN KEY (theater_id) REFERENCES theaters(theater_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 11. AUDITORIUMS
CREATE TABLE auditoriums
(
    auditorium_id INT AUTO_INCREMENT PRIMARY KEY,
    theater_id INT NOT NULL,
    auditorium_name VARCHAR(50) NOT NULL,
    seat_capacity INT NOT NULL,
    screen_type VARCHAR(50),   -- Standard, IMAX, 3D, etc.
    audio_system VARCHAR(50),
    status VARCHAR(20) DEFAULT 'Available',
    CONSTRAINT fk_auditoriums_theater
        FOREIGN KEY (theater_id) REFERENCES theaters(theater_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- 12. SEATS
CREATE TABLE seats
(
    seat_id INT AUTO_INCREMENT PRIMARY KEY,
    auditorium_id INT NOT NULL,
    seat_row VARCHAR(10) NOT NULL,
    seat_number INT NOT NULL,
    seat_type VARCHAR(30) DEFAULT 'Regular',
    is_accessible BOOLEAN DEFAULT FALSE,
    CONSTRAINT fk_seats_auditorium
        FOREIGN KEY (auditorium_id) REFERENCES auditoriums(auditorium_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT uq_seat_location UNIQUE (auditorium_id, seat_row, seat_number)
) ENGINE=InnoDB;

-- 13. PROJECTORS
CREATE TABLE projectors
(
    projector_id INT AUTO_INCREMENT PRIMARY KEY,
    auditorium_id INT NOT NULL,
    projector_brand VARCHAR(60),
    projector_model VARCHAR(60),
    serial_number VARCHAR(100) UNIQUE,
    resolution VARCHAR(30),
    install_date DATE,
    last_service_date DATE,
    status VARCHAR(20) DEFAULT 'Operational',
    CONSTRAINT fk_projectors_auditorium
        FOREIGN KEY (auditorium_id) REFERENCES auditoriums(auditorium_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- 14. MOVIES
CREATE TABLE movies
(
    movie_id INT AUTO_INCREMENT PRIMARY KEY,
    distributor_id INT,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    release_date DATE,
    runtime_minutes INT,
    rating VARCHAR(10),
    language VARCHAR(50),
    country VARCHAR(60),
    box_office_budget DECIMAL(12,2),
    status VARCHAR(20) DEFAULT 'Now Showing',
    CONSTRAINT fk_movies_distributor
        FOREIGN KEY (distributor_id) REFERENCES distributors_studios(distributor_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL
) ENGINE=InnoDB;

-- 15. MOVIE GENRE MAP (bridge table)
CREATE TABLE movie_genre_map
(
    movie_id INT NOT NULL,
    genre_id INT NOT NULL,
    PRIMARY KEY (movie_id, genre_id),
    CONSTRAINT fk_movie_genre_map_movie
        FOREIGN KEY (movie_id) REFERENCES movies(movie_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_movie_genre_map_genre
        FOREIGN KEY (genre_id) REFERENCES movie_genres(genre_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- 16. MOVIE POSTERS
CREATE TABLE movie_posters
(
    poster_id INT AUTO_INCREMENT PRIMARY KEY,
    movie_id INT NOT NULL,
    poster_url VARCHAR(255),
    poster_type VARCHAR(50),  -- teaser, official, banner
    upload_date DATE,
    CONSTRAINT fk_movie_posters_movie
        FOREIGN KEY (movie_id) REFERENCES movies(movie_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- 17. ADVERTISEMENTS
CREATE TABLE advertisements
(
    advertisement_id INT AUTO_INCREMENT PRIMARY KEY,
    theater_id INT NOT NULL,
    movie_id INT,
    advertiser_name VARCHAR(120),
    ad_title VARCHAR(120) NOT NULL,
    ad_type VARCHAR(50),   -- video, poster, digital slide
    start_date DATE,
    end_date DATE,
    cost DECIMAL(10,2),
    CONSTRAINT fk_advertisements_theater
        FOREIGN KEY (theater_id) REFERENCES theaters(theater_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_advertisements_movie
        FOREIGN KEY (movie_id) REFERENCES movies(movie_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL
) ENGINE=InnoDB;

-- 18. SHOWTIMES
CREATE TABLE showtimes
(
    showtime_id INT AUTO_INCREMENT PRIMARY KEY,
    movie_id INT NOT NULL,
    auditorium_id INT NOT NULL,
    show_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    format_type VARCHAR(30),   -- 2D, 3D, IMAX
    base_ticket_price DECIMAL(10,2) NOT NULL,
    available_status VARCHAR(20) DEFAULT 'Scheduled',
    CONSTRAINT fk_showtimes_movie
        FOREIGN KEY (movie_id) REFERENCES movies(movie_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_showtimes_auditorium
        FOREIGN KEY (auditorium_id) REFERENCES auditoriums(auditorium_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- 19. EMPLOYEE SHIFTS
CREATE TABLE employee_shifts
(
    shift_id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    theater_id INT NOT NULL,
    shift_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    shift_role VARCHAR(80),
    CONSTRAINT fk_employee_shifts_employee
        FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_employee_shifts_theater
        FOREIGN KEY (theater_id) REFERENCES theaters(theater_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 20. FOOD / DRINKS
CREATE TABLE food_drinks
(
    food_drink_id INT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(100) NOT NULL,
    category VARCHAR(50),   -- popcorn, candy, soda, combo
    size_option VARCHAR(30),
    unit_price DECIMAL(10,2) NOT NULL,
    supplier_id INT,
    active_flag BOOLEAN DEFAULT TRUE,
    CONSTRAINT fk_food_drinks_supplier
        FOREIGN KEY (supplier_id) REFERENCES suppliers_vendors(supplier_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL
) ENGINE=InnoDB;

-- 21. INVENTORY
CREATE TABLE inventory
(
    inventory_id INT AUTO_INCREMENT PRIMARY KEY,
    theater_id INT NOT NULL,
    food_drink_id INT NOT NULL,
    supplier_id INT,
    quantity_on_hand INT NOT NULL DEFAULT 0,
    reorder_level INT DEFAULT 0,
    last_restock_date DATE,
    unit_cost DECIMAL(10,2),
    CONSTRAINT fk_inventory_theater
        FOREIGN KEY (theater_id) REFERENCES theaters(theater_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_inventory_food_drink
        FOREIGN KEY (food_drink_id) REFERENCES food_drinks(food_drink_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_inventory_supplier
        FOREIGN KEY (supplier_id) REFERENCES suppliers_vendors(supplier_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT uq_inventory_item UNIQUE (theater_id, food_drink_id)
) ENGINE=InnoDB;

-- 22. MAINTENANCE RECORDS
CREATE TABLE maintenance_records
(
    maintenance_id INT AUTO_INCREMENT PRIMARY KEY,
    theater_id INT NOT NULL,
    auditorium_id INT,
    projector_id INT,
    employee_id INT,
    maintenance_date DATE NOT NULL,
    issue_description VARCHAR(255) NOT NULL,
    action_taken VARCHAR(255),
    maintenance_cost DECIMAL(10,2),
    status VARCHAR(20) DEFAULT 'Completed',
    CONSTRAINT fk_maintenance_theater
        FOREIGN KEY (theater_id) REFERENCES theaters(theater_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_maintenance_auditorium
        FOREIGN KEY (auditorium_id) REFERENCES auditoriums(auditorium_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_maintenance_projector
        FOREIGN KEY (projector_id) REFERENCES projectors(projector_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_maintenance_employee
        FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL
) ENGINE=InnoDB;

-- 23. ONLINE BOOKINGS
CREATE TABLE online_bookings
(
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    showtime_id INT NOT NULL,
    theater_id INT,
    promotion_id INT,
    booking_datetime DATETIME DEFAULT CURRENT_TIMESTAMP,
    booking_status VARCHAR(20) DEFAULT 'Confirmed',
    total_amount DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_online_bookings_customer
        FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_online_bookings_showtime
        FOREIGN KEY (showtime_id) REFERENCES showtimes(showtime_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_online_bookings_theater
        FOREIGN KEY (theater_id) REFERENCES theaters(theater_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_online_bookings_promotion
        FOREIGN KEY (promotion_id) REFERENCES promotions_discounts(promotion_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL
) ENGINE=InnoDB;

-- 24. TICKETS
CREATE TABLE tickets
(
    ticket_id INT AUTO_INCREMENT PRIMARY KEY,
    showtime_id INT NOT NULL,
    seat_id INT NOT NULL,
    customer_id INT,
    booking_id INT,
    promotion_id INT,
    ticket_price DECIMAL(10,2) NOT NULL,
    ticket_status VARCHAR(20) DEFAULT 'Valid',
    purchase_datetime DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tickets_showtime
        FOREIGN KEY (showtime_id) REFERENCES showtimes(showtime_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_tickets_seat
        FOREIGN KEY (seat_id) REFERENCES seats(seat_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_tickets_customer
        FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_tickets_booking
        FOREIGN KEY (booking_id) REFERENCES online_bookings(booking_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_tickets_promotion
        FOREIGN KEY (promotion_id) REFERENCES promotions_discounts(promotion_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT uq_ticket_showtime_seat UNIQUE (showtime_id, seat_id)
) ENGINE=InnoDB;

-- 25. CONCESSION ORDERS
CREATE TABLE concession_orders
(
    concession_order_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT,
    theater_id INT NOT NULL,
    employee_id INT,
    promotion_id INT,
    order_datetime DATETIME DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10,2) NOT NULL,
    order_status VARCHAR(20) DEFAULT 'Completed',
    CONSTRAINT fk_concession_orders_customer
        FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_concession_orders_theater
        FOREIGN KEY (theater_id) REFERENCES theaters(theater_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_concession_orders_employee
        FOREIGN KEY (employee_id) REFERENCES employees(employee_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_concession_orders_promotion
        FOREIGN KEY (promotion_id) REFERENCES promotions_discounts(promotion_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL
) ENGINE=InnoDB;

-- 26. CONCESSION ORDER ITEMS
CREATE TABLE concession_order_items
(
    concession_order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    concession_order_id INT NOT NULL,
    food_drink_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    line_total DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_concession_order_items_order
        FOREIGN KEY (concession_order_id) REFERENCES concession_orders(concession_order_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_concession_order_items_food_drink
        FOREIGN KEY (food_drink_id) REFERENCES food_drinks(food_drink_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 27. PAYMENTS
CREATE TABLE payments
(
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT,
    booking_id INT,
    ticket_id INT,
    concession_order_id INT,
    payment_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    payment_method VARCHAR(30) NOT NULL,   -- Cash, Credit Card, Debit Card, Online
    amount DECIMAL(10,2) NOT NULL,
    payment_status VARCHAR(20) DEFAULT 'Paid',
    transaction_reference VARCHAR(100),
    CONSTRAINT fk_payments_customer
        FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_payments_booking
        FOREIGN KEY (booking_id) REFERENCES online_bookings(booking_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_payments_ticket
        FOREIGN KEY (ticket_id) REFERENCES tickets(ticket_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_payments_concession_order
        FOREIGN KEY (concession_order_id) REFERENCES concession_orders(concession_order_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL
) ENGINE=InnoDB;

-- 28. RESUPPLY ORDERS
CREATE TABLE resupply_orders
(
    resupply_id INT AUTO_INCREMENT PRIMARY KEY,
    theater_id INT NOT NULL,
    inventory_id INT NOT NULL,
    supplier_id INT,
    requested_quantity INT NOT NULL,
    request_date DATE NOT NULL DEFAULT (CURRENT_DATE),
    expected_delivery_date DATE NOT NULL,
    status VARCHAR(30) DEFAULT 'Scheduled',
    notes VARCHAR(255),
    CONSTRAINT fk_resupply_theater
        FOREIGN KEY (theater_id) REFERENCES theaters(theater_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_resupply_inventory
        FOREIGN KEY (inventory_id) REFERENCES inventory(inventory_id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_resupply_supplier
        FOREIGN KEY (supplier_id) REFERENCES suppliers_vendors(supplier_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL
) ENGINE=InnoDB;

UPDATE showtimes
SET show_date = CURDATE() + INTERVAL (showtime_id % 7) DAY,
    available_status = 'Scheduled';