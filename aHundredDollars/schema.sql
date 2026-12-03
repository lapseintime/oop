-- =====================================================================
--  Wired-In database (MySQL / MariaDB)
--  Run this once, e.g. in phpMyAdmin (SQL tab) or:
--      mysql -u root -p < schema.sql
--  Tables: users, member_sequence, bookings, attendance
-- =====================================================================

CREATE DATABASE IF NOT EXISTS wiredin_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE wiredin_db;

-- Every account that can log in: staff (ADMIN) and gym members (MEMBER)
CREATE TABLE IF NOT EXISTS users (
    member_id               CHAR(4)      NOT NULL,            -- 4-digit login ID, e.g. 0132
    first_name              VARCHAR(50)  NOT NULL,
    last_name               VARCHAR(50)  NOT NULL,
    pin_salt                VARCHAR(64)  NOT NULL,            -- Base64 salt
    pin_hash                VARCHAR(64)  NOT NULL,            -- Base64 PBKDF2 hash (never the real PIN)
    role                    ENUM('ADMIN', 'MEMBER') NOT NULL DEFAULT 'MEMBER',
    membership_type         ENUM('NONE', 'ANNUAL', 'QUARTERLY', 'MONTHLY', '2-WEEKS')
                                         NOT NULL DEFAULT 'NONE',
    membership_status       ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'INACTIVE',
    membership_start_date   DATE         NULL,
    membership_expiry_date  DATE         NULL,
    created_at              TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (member_id),
    INDEX idx_users_role (role)
);

-- Holds the next number used to create a member ID (0001, 0002, ...)
CREATE TABLE IF NOT EXISTS member_sequence (
    id           INT NOT NULL,
    next_number  INT NOT NULL,
    PRIMARY KEY (id)
);

-- History of every plan a member booked
CREATE TABLE IF NOT EXISTS bookings (
    booking_id       INT          NOT NULL AUTO_INCREMENT,
    member_id        CHAR(4)      NOT NULL,
    membership_type  ENUM('ANNUAL', 'QUARTERLY', 'MONTHLY', '2-WEEKS') NOT NULL,
    start_date       DATE         NOT NULL,
    expiry_date      DATE         NOT NULL,
    booked_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (booking_id),
    CONSTRAINT fk_bookings_member FOREIGN KEY (member_id)
        REFERENCES users (member_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_booking_dates CHECK (expiry_date > start_date)
);

-- One row each time a member with a running plan logs in at the gym
CREATE TABLE IF NOT EXISTS attendance (
    attendance_id  INT        NOT NULL AUTO_INCREMENT,
    member_id      CHAR(4)    NOT NULL,
    check_in_time  TIMESTAMP  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (attendance_id),
    INDEX idx_attendance_time (check_in_time),
    CONSTRAINT fk_attendance_member FOREIGN KEY (member_id)
        REFERENCES users (member_id) ON DELETE CASCADE ON UPDATE CASCADE
);

-- Member IDs start at 0001 (0000 is kept for the admin account)
INSERT IGNORE INTO member_sequence (id, next_number) VALUES (1, 1);

-- Default front desk account: ID 0000, PIN 0000. Change it after the first run.
-- To make a new PIN hash, run service.PinHasher with the PIN as argument.
INSERT IGNORE INTO users (member_id, first_name, last_name, pin_salt, pin_hash, role)
VALUES ('0000', 'Front', 'Desk',
        'cEQ1hDlXR/uMHAg8/Xddcw==',
        'f8ZyDIIHagG3KzeH/PP/Fomz10Irnj+oHnk5R5YzdjQ=',
        'ADMIN');
