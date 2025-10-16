-- create database and switch to it
CREATE DATABASE IF NOT EXISTS `library`
  DEFAULT CHARACTER SET = utf8mb4
  DEFAULT COLLATE = utf8mb4_unicode_ci;
USE `library`;

-- Many-to-Many tables first
DROP TABLE IF EXISTS `book_keyword`;
DROP TABLE IF EXISTS `contributions`;
DROP TABLE IF EXISTS `author_book`;

-- Dependent tables
DROP TABLE IF EXISTS `borrow_history`;
DROP TABLE IF EXISTS `borrow_request`;
DROP TABLE IF EXISTS `blacklist_sanction`;
DROP TABLE IF EXISTS `stock`;

-- Independent tables with foreign keys pointing to them
DROP TABLE IF EXISTS `user`;
DROP TABLE IF EXISTS `edition`;
DROP TABLE IF EXISTS `book`;
DROP TABLE IF EXISTS `writer`;
DROP TABLE IF EXISTS `contributors`;
DROP TABLE IF EXISTS `borrow_group`;
DROP TABLE IF EXISTS `admin_permission`;
DROP TABLE IF EXISTS `keyword`;

-- Delete previously created user
DROP USER IF EXISTS 'library'@'localhost';

-- Create the user (you can replace 'StrongPassword' with your own)
CREATE USER IF NOT EXISTS 'library'@'localhost' IDENTIFIED BY 'StrongPassword';

-- Grant privileges
GRANT SELECT, INSERT, UPDATE, DELETE
      ON `library`.*
          TO 'library'@'localhost';

-- Apply changes
FLUSH PRIVILEGES;

-- table: keyword
CREATE TABLE `keyword` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `word` TEXT NOT NULL,
    PRIMARY KEY (`id`)
);

-- table: contributors
CREATE TABLE `contributors` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `first_name` VARCHAR(100) NOT NULL,
    `last_name` VARCHAR(100) NOT NULL,
    PRIMARY KEY (`id`)
);

-- table: writer
CREATE TABLE `writer` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `first_name` VARCHAR(100) NOT NULL,
    `last_name` VARCHAR(100) NOT NULL,
    `birthdate` DATE NOT NULL,
    PRIMARY KEY (`id`)
);

-- table: borrow_group
CREATE TABLE `borrow_group` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100),
    `max_amount` INT UNSIGNED NOT NULL,
    `max_duration` INT UNSIGNED NOT NULL COMMENT 'duration in days',
    PRIMARY KEY (`id`)
);

-- table: admin_permission
CREATE TABLE `admin_permission` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `description` TEXT NULL,
    PRIMARY KEY (`id`)
);

CREATE TABLE `user` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `email` VARCHAR(255) NOT NULL UNIQUE,
    `first_name` VARCHAR(100) NOT NULL,
    `last_name` VARCHAR(100) NOT NULL,
    `password` CHAR(64) NOT NULL COMMENT 'salted SHA-256 hash',
    `permission` INT UNSIGNED NULL,
    `borrow_group` INT UNSIGNED NOT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_user_admin_permission`
        FOREIGN KEY (`permission`) REFERENCES `admin_permission`(`id`)
            ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `fk_user_borrow_group`
        FOREIGN KEY (`borrow_group`) REFERENCES `borrow_group`(`id`)
            ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE `book` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(255) NOT NULL,
    `first_release_year` YEAR NOT NULL,
    PRIMARY KEY (`id`)
);

CREATE TABLE `edition` (
    `isbn` CHAR(13) NOT NULL,
    `editor` VARCHAR(255) NOT NULL,
    `release_year` YEAR NOT NULL,
    `book` INT UNSIGNED NOT NULL,
    PRIMARY KEY (`isbn`),
    CONSTRAINT `fk_edition_book`
        FOREIGN KEY (`book`) REFERENCES `book`(`id`)
            ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE `blacklist_sanction` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `start` DATE NOT NULL,
    `end` DATE NOT NULL,
    `description` TEXT NOT NULL,
    `user` INT UNSIGNED NOT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_blacklist_user`
        FOREIGN KEY (`user`) REFERENCES `user`(`id`)
            ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE `borrow_request` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `sent_date` DATE NOT NULL,
    `status` VARCHAR(50) NOT NULL,
    `isbn` CHAR(13) NOT NULL,
    `user` INT UNSIGNED NOT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_borrow_request_edition`
        FOREIGN KEY (`isbn`) REFERENCES `edition`(`isbn`)
            ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_borrow_request_user`
        FOREIGN KEY (`user`) REFERENCES `user`(`id`)
            ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE `stock` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `condition` TEXT NOT NULL,
    `additional_info` TEXT NULL,
    `isbn` CHAR(13) NOT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_stock_edition`
        FOREIGN KEY (`isbn`) REFERENCES `edition`(`isbn`)
            ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE `borrow_history` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `start` DATE NOT NULL,
    `due_to` DATE NOT NULL,
    `retrieved` BOOLEAN NOT NULL DEFAULT FALSE,
    `stock_id` INT UNSIGNED NOT NULL,
    `user` INT UNSIGNED NOT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_borrow_history_stock`
        FOREIGN KEY (`stock_id`) REFERENCES `stock`(`id`)
            ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_borrow_history_user`
        FOREIGN KEY (`user`) REFERENCES `user`(`id`)
            ON DELETE RESTRICT ON UPDATE CASCADE
);


CREATE TABLE `book_keyword` (
    `book` INT UNSIGNED NOT NULL,
    `keyword` INT UNSIGNED NOT NULL,
    PRIMARY KEY (`book`, `keyword`),
    CONSTRAINT `fk_bookkeyword_book`
        FOREIGN KEY (`book`) REFERENCES `book`(`id`)
            ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_bookkeyword_keyword`
        FOREIGN KEY (`keyword`) REFERENCES `keyword`(`id`)
            ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE `contributions` (
    `contributor` INT UNSIGNED NOT NULL,
    `isbn` CHAR(13) NOT NULL,
    PRIMARY KEY (`contributor`, `isbn`),
    CONSTRAINT `fk_contributions_contributor`
        FOREIGN KEY (`contributor`) REFERENCES `contributors`(`id`)
            ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_contributions_edition`
        FOREIGN KEY (`isbn`) REFERENCES `edition`(`isbn`)
            ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE `author_book` (
    `writer` INT UNSIGNED NOT NULL,
    `book` INT UNSIGNED NOT NULL,
    PRIMARY KEY (`writer`, `book`),
    CONSTRAINT `fk_authorbook_writer`
        FOREIGN KEY (`writer`) REFERENCES `writer`(`id`)
            ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_authorbook_book`
        FOREIGN KEY (`book`) REFERENCES `book`(`id`)
            ON DELETE CASCADE ON UPDATE CASCADE
);

-- -----------------------------
-- Sample data for library DB
-- -----------------------------

-- admin_permission
INSERT INTO `admin_permission` (`name`, `description`) VALUES
    ('super_admin', 'Full access to all operations'),
    ('moderator', 'Can manage users and borrow requests');

-- borrow_group
INSERT INTO `borrow_group` (`name`, `max_amount`, `max_duration`) VALUES
    ("Default", 5, 30),
    ("Trusted", 10, 60);

-- user
INSERT INTO `user` (`email`, `first_name`, `last_name`, `password`, `permission`, `borrow_group`) VALUES
    ('alice@example.com', 'Alice', 'Wonderland', 'e3afed0047b08059d0fada10f400c1e5', 1, 1),
    ('bob@example.com', 'Bob', 'Builder', '5f4dcc3b5aa765d61d8327deb882cf99', NULL, 2);

-- keyword
INSERT INTO `keyword` (`word`) VALUES
    ('Fantasy'),
    ('Science Fiction'),
    ('Programming'),
    ('History');

-- writer
INSERT INTO `writer` (`first_name`, `last_name`, `birthdate`) VALUES
    ('J.K.', 'Rowling', '1965-07-31'),
    ('Isaac', 'Asimov', '1920-01-02');

-- contributors
INSERT INTO `contributors` (`first_name`, `last_name`) VALUES
    ('John', 'Doe'),
    ('Jane', 'Smith');

-- book
INSERT INTO `book` (`title`, `first_release_year`) VALUES
    ('Harry Potter and the Philosopher''s Stone', 1997),
    ('Foundation', 1951);

-- edition
INSERT INTO `edition` (`isbn`, `editor`, `release_year`, `book`) VALUES
    ('9780747532699', 'Bloomsbury', 1997, 1),
    ('9780553293357', 'Gnome Press', 1951, 2);

-- book_keyword (many-to-many)
INSERT INTO `book_keyword` (`book`, `keyword`) VALUES
    (1, 1), -- Harry Potter -> Fantasy
    (2, 2); -- Foundation -> Science Fiction

-- contributions (many-to-many)
INSERT INTO `contributions` (`contributor`, `isbn`) VALUES
    (1, '9780747532699'),
    (2, '9780553293357');

-- author_book (many-to-many)
INSERT INTO `author_book` (`writer`, `book`) VALUES
    (1, 1),
    (2, 2);

-- stock
INSERT INTO `stock` (`condition`, `additional_info`, `isbn`) VALUES
    ('New', NULL, '9780747532699'),
    ('Used - good', 'Slightly worn cover', '9780553293357');

-- borrow_request
INSERT INTO `borrow_request` (`sent_date`, `status`, `isbn`, `user`) VALUES
    ('2025-10-10', 'pending', '9780747532699', 1),
    ('2025-10-11', 'approved', '9780553293357', 2);

-- borrow_history
INSERT INTO `borrow_history` (`start`, `due_to`, `retrieved`, `stock_id`, `user`) VALUES
    ('2025-09-01', '2025-09-30', 1, 1, 1),
    ('2025-10-01', '2025-10-30', 0, 2, 2);

-- blacklist_sanction
INSERT INTO `blacklist_sanction` (`start`, `end`, `description`, `user`) VALUES
    ('2025-08-01', '2025-08-15', 'Late return of borrowed book', 2);
