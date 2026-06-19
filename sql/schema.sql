CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

CREATE TABLE IF NOT EXISTS books (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    isbn             VARCHAR(20)  NOT NULL UNIQUE,
    title            VARCHAR(255) NOT NULL,
    author           VARCHAR(255) NOT NULL,
    total_copies     INT          NOT NULL DEFAULT 1,
    available_copies INT          NOT NULL DEFAULT 1,
    CONSTRAINT chk_copies CHECK (available_copies >= 0 AND available_copies <= total_copies)
);

CREATE TABLE IF NOT EXISTS students (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20)  NOT NULL UNIQUE,
    name       VARCHAR(255) NOT NULL,
    email      VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS transactions (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    book_id     INT       NOT NULL,
    student_id  INT       NOT NULL,
    borrow_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    return_date TIMESTAMP NULL,
    status      ENUM('BORROWED', 'RETURNED') NOT NULL DEFAULT 'BORROWED',
    FOREIGN KEY (book_id) REFERENCES books(id),
    FOREIGN KEY (student_id) REFERENCES students(id)
);

INSERT INTO books (isbn, title, author, total_copies, available_copies) VALUES
    ('978-0134685991', 'Effective Java', 'Joshua Bloch', 3, 3),
    ('978-0132350884', 'Clean Code', 'Robert C. Martin', 2, 2),
    ('978-0201633610', 'Design Patterns', 'Gamma et al.', 1, 1);

INSERT INTO students (student_id, name, email) VALUES
    ('STU001', 'Alice Johnson', 'alice@university.edu'),
    ('STU002', 'Bob Smith', 'bob@university.edu'),
    ('STU003', 'Carol Davis', 'carol@university.edu'),
    ('STU004', 'David Wilson', 'david@university.edu');
