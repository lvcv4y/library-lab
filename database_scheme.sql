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
    `first_release_year` SMALLINT UNSIGNED NOT NULL,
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

-- --------------------------------------
-- Sample data for debugging, thanks chat
-- --------------------------------------

-- admin_permission
INSERT INTO `admin_permission` (`name`, `description`) VALUES
    ('admin', 'Full access to all operations.'),
    ('none', 'No permission. Same as null value.');

-- ============================================================
-- TABLE: borrow_group
-- ============================================================
INSERT INTO `borrow_group` (`name`, `max_amount`, `max_duration`) VALUES
                                                                      ('Standard', 5, 30),
                                                                      ('Premium', 10, 60);

-- ============================================================
-- TABLE: user
-- ============================================================
INSERT INTO `user` (`email`, `first_name`, `last_name`, `password`, `permission`, `borrow_group`) VALUES
                                                                                                      ('admin@library.com', 'Alice', 'Dupont', SHA2('adminpass', 256), 1, 2),
                                                                                                      ('bob@example.com', 'Bob', 'Martin', SHA2('bobpass', 256), NULL, 1),
                                                                                                      ('claire@example.com', 'Claire', 'Durand', SHA2('clairepass', 256), NULL, 1),
                                                                                                      ('david@example.com', 'David', 'Moreau', SHA2('davidpass', 256), NULL, 1),
                                                                                                      ('emma@example.com', 'Emma', 'Leroy', SHA2('emmapass', 256), NULL, 2);

-- ============================================================
-- TABLE: writer
-- ============================================================
INSERT INTO `writer` (`first_name`, `last_name`, `birthdate`) VALUES
                                                                  ('Jules', 'Verne', '1828-02-08'),
                                                                  ('H. G.', 'Wells', '1866-09-21'),
                                                                  ('Mary', 'Shelley', '1797-08-30'),
                                                                  ('George', 'Orwell', '1903-06-25'),
                                                                  ('Aldous', 'Huxley', '1894-07-26'),
                                                                  ('Isaac', 'Asimov', '1920-01-02'),
                                                                  ('Arthur', 'Clarke', '1917-12-16');

-- ============================================================
-- TABLE: contributors
-- ============================================================
INSERT INTO `contributors` (`first_name`, `last_name`) VALUES
                                                           ('Jean', 'Lefèvre'),
                                                           ('Anna', 'Blake'),
                                                           ('Sophie', 'Lambert'),
                                                           ('Marc', 'Dubois'),
                                                           ('Laura', 'Petit');

-- ============================================================
-- TABLE: keyword
-- ============================================================
INSERT INTO `keyword` (`word`) VALUES
                                   ('Science-fiction'),
                                   ('Aventure'),
                                   ('Utopie'),
                                   ('Classique'),
                                   ('Roman'),
                                   ('Technologie'),
                                   ('Exploration'),
                                   ('Dystopie');

-- ============================================================
-- TABLE: book
-- ============================================================
INSERT INTO `book` (`title`, `first_release_year`) VALUES
                                                       ('Vingt mille lieues sous les mers', 1870),
                                                       ('La machine à explorer le temps', 1895),
                                                       ('Frankenstein', 1818),
                                                       ('1984', 1949),
                                                       ('Le Meilleur des mondes', 1932),
                                                       ('Fondation', 1951),
                                                       ('Les Enfants d\'Icare', 1953),
('De la Terre à la Lune', 1865),
('L\'île mystérieuse', 1874),
                                                       ('La Guerre des mondes', 1898);

-- ============================================================
-- TABLE: edition
-- ============================================================
INSERT INTO `edition` (`isbn`, `editor`, `release_year`, `book`) VALUES
                                                                     ('9782070612758', 'Gallimard', 2010, 1),
                                                                     ('9782253006329', 'Livre de Poche', 1995, 1),
                                                                     ('9782070373796', 'Gallimard', 2001, 2),
                                                                     ('9782070368228', 'Gallimard', 1999, 3),
                                                                     ('9782070368229', 'Penguin Classics', 2018, 3),
                                                                     ('9782070363629', 'Gallimard', 2000, 4),
                                                                     ('9782253006328', 'Livre de Poche', 2005, 5),
                                                                     ('9782070363612', 'HarperCollins', 2012, 6),
                                                                     ('9782070363613', 'Folio SF', 2008, 7),
                                                                     ('9782070363614', 'Gallimard', 2006, 8);

-- ============================================================
-- TABLE: stock (exemplaires physiques)
-- ============================================================
INSERT INTO `stock` (`condition`, `additional_info`, `isbn`) VALUES
                                                                 ('Bon état', 'Ancienne édition, couverture usée', '9782070612758'),
                                                                 ('Neuf', NULL, '9782070612758'),
                                                                 ('Usé', 'Pages jaunies', '9782253006329'),
                                                                 ('Bon état', NULL, '9782070373796'),
                                                                 ('Très bon état', NULL, '9782070368228'),
                                                                 ('Neuf', NULL, '9782070368229'),
                                                                 ('Bon état', NULL, '9782070363629'),
                                                                 ('Très bon état', NULL, '9782253006328'),
                                                                 ('Neuf', NULL, '9782070363612'),
                                                                 ('Neuf', 'Exemplaire dédicacé', '9782070363613'),
                                                                 ('Bon état', NULL, '9782070363613'),
                                                                 ('Usé', 'Coins abîmés', '9782070363614'),
                                                                 ('Bon état', NULL, '9782070363614'),
                                                                 ('Bon état', NULL, '9782070363614'),
                                                                 ('Neuf', NULL, '9782070363614');

-- ============================================================
-- TABLE: author_book (liens auteurs ↔ livres)
-- ============================================================
INSERT INTO `author_book` (`writer`, `book`) VALUES
                                                 (1, 1),  -- Jules Verne - Vingt mille lieues sous les mers
                                                 (1, 8),  -- Jules Verne - De la Terre à la Lune
                                                 (1, 9),  -- Jules Verne - L'île mystérieuse
                                                 (2, 2),  -- H.G. Wells - La machine à explorer le temps
                                                 (2, 10), -- H.G. Wells - La Guerre des mondes
                                                 (3, 3),  -- Mary Shelley - Frankenstein
                                                 (4, 4),  -- George Orwell - 1984
                                                 (5, 5),  -- Aldous Huxley - Le Meilleur des mondes
                                                 (6, 6),  -- Isaac Asimov - Fondation
                                                 (7, 7),  -- Arthur Clarke - Les Enfants d'Icare
                                                 (6, 7);  -- Clarke + Asimov collaboration

-- ============================================================
-- TABLE: contributions (contributeurs des éditions)
-- ============================================================
INSERT INTO `contributions` (`contributor`, `isbn`) VALUES
                                                        (1, '9782070612758'),  -- Jean Lefèvre - préface
                                                        (2, '9782070368228'),  -- Anna Blake - traductrice
                                                        (3, '9782070368229'),  -- Sophie Lambert - annotations
                                                        (4, '9782070363612'),  -- Marc Dubois - relecture
                                                        (5, '9782070363613'),  -- Laura Petit - postface
                                                        (1, '9782070363614');  -- Jean Lefèvre - introduction

-- ============================================================
-- TABLE: book_keyword
-- ============================================================
INSERT INTO `book_keyword` (`book`, `keyword`) VALUES
                                                   (1, 1), (1, 2), (1, 4),   -- Science-fiction, Aventure, Classique
                                                   (2, 1), (2, 7), (2, 4),
                                                   (3, 1), (3, 5), (3, 4),
                                                   (4, 8), (4, 4),
                                                   (5, 3), (5, 8),
                                                   (6, 1), (6, 6),
                                                   (7, 1), (7, 6),
                                                   (8, 1), (8, 2),
                                                   (9, 1), (9, 2),
                                                   (10, 1), (10, 7);

-- ============================================================
-- TABLE: borrow_history (historique d'emprunts)
-- ============================================================
INSERT INTO `borrow_history` (`start`, `due_to`, `retrieved`, `stock_id`, `user`) VALUES
                                                                                      ('2025-10-01', '2025-10-30', TRUE, 1, 2),
                                                                                      ('2025-10-05', '2025-11-05', FALSE, 3, 3),
                                                                                      ('2025-09-15', '2025-10-15', TRUE, 4, 4),
                                                                                      ('2025-10-20', '2025-11-20', FALSE, 5, 5);

-- ============================================================
-- TABLE: borrow_request
-- ============================================================
INSERT INTO `borrow_request` (`sent_date`, `status`, `isbn`, `user`) VALUES
                                                                         ('2025-10-15', 'approved', '9782070368228', 3),
                                                                         ('2025-10-25', 'pending', '9782070363613', 4),
                                                                         ('2025-11-01', 'denied', '9782070363614', 2);

-- ============================================================
-- TABLE: blacklist_sanction
-- ============================================================
INSERT INTO `blacklist_sanction` (`start`, `end`, `description`, `user`) VALUES
    ('2025-09-01', '2025-09-15', 'Retard de restitution de livre', 4);
