CREATE DATABASE smartfix_db;
USE smartfix_db;
SELECT DATABASE();

CREATE TABLE departments (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

INSERT INTO departments (name, description) VALUES
('Electrical', 'Electrical and power related maintenance'),
('Plumbing', 'Water supply and plumbing related maintenance'),
('IT', 'Network, Wi-Fi and computer related maintenance'),
('Cleaning', 'Cleaning and sanitation related maintenance'),
('Equipment', 'Projectors, laboratory and other equipment'),
('Furniture', 'Tables, chairs, doors and other furniture');

SELECT * FROM departments;

CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    department_id INT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_user_department
        FOREIGN KEY (department_id)
        REFERENCES departments(id)
);

CREATE TABLE complaints (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(200) NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
    created_by INT NOT NULL,
    department_id INT,
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP 
               ON UPDATE CURRENT_TIMESTAMP,
               
    resolved_at TIMESTAMP NULL,

    CONSTRAINT fk_complaint_user
        FOREIGN KEY (created_by)
        REFERENCES users(id),

    CONSTRAINT fk_complaint_department
        FOREIGN KEY (department_id)
        REFERENCES departments(id)
);

CREATE TABLE assignments (
    id INT PRIMARY KEY AUTO_INCREMENT,
    complaint_id INT NOT NULL,
    staff_id INT NOT NULL,
    assigned_by INT NOT NULL,
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_assignment_complaint
        FOREIGN KEY (complaint_id)
        REFERENCES complaints(id),

    CONSTRAINT fk_assignment_staff
        FOREIGN KEY (staff_id)
        REFERENCES users(id),

    CONSTRAINT fk_assignment_admin
        FOREIGN KEY (assigned_by)
        REFERENCES users(id)
);


CREATE TABLE complaint_history (
    id INT PRIMARY KEY AUTO_INCREMENT,
    complaint_id INT NOT NULL,
    old_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    changed_by INT NOT NULL,
    remarks VARCHAR(500),
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_history_complaint
        FOREIGN KEY (complaint_id)
        REFERENCES complaints(id),

    CONSTRAINT fk_history_user
        FOREIGN KEY (changed_by)
        REFERENCES users(id)
);


CREATE TABLE feedback (
    id INT PRIMARY KEY AUTO_INCREMENT,
    complaint_id INT NOT NULL UNIQUE,
    user_id INT NOT NULL,
    rating INT NOT NULL,
    comment VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_feedback_complaint
        FOREIGN KEY (complaint_id)
        REFERENCES complaints(id),

    CONSTRAINT fk_feedback_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT chk_feedback_rating
        CHECK (rating BETWEEN 1 AND 5)
);







---------------------------------
drop table feedback;



SHOW TABLES; 
DESCRIBE users;
DESCRIBE complaints;


-- adding test data for testing purpose

INSERT INTO users (name, email, password, role, department_id) VALUES
('Rahul Sharma', 'rahul@student.com', 'test123', 'STUDENT', NULL),
('Amit Kumar', 'amit@college.com', 'test123', 'STAFF', 3),
('Admin User', 'admin@college.com', 'test123', 'ADMIN', NULL);

SELECT * FROM users;

SELECT id, name, role, department_id FROM users;

INSERT INTO complaints
(title, description, location, priority, status, created_by, department_id) VALUES
(
    'WiFi not working','Internet connection is not working in Computer Lab 2','Computer Lab 2','HIGH','SUBMITTED',1,3
);

SELECT * FROM complaints;

INSERT INTO assignments (complaint_id, staff_id, assigned_by) VALUES (1, 2, 3);
SELECT * FROM assignments;

INSERT INTO complaint_history (complaint_id, old_status, new_status, changed_by, remarks) VALUES
( 1,'SUBMITTED','ASSIGNED',3,'Complaint assigned to IT staff' );
SELECT * FROM complaint_history;

show tables;


DESCRIBE departments;
DESCRIBE users;
DESCRIBE complaints;
DESCRIBE assignments;
DESCRIBE complaint_history;
DESCRIBE feedback;

ALTER TABLE users MODIFY COLUMN role VARCHAR(50) NOT NULL;

USE smartfix_db;

SHOW CREATE TABLE complaints;
select * from users;



USE smartfix_db;
SHOW TABLES;

SELECT * FROM departments;
SELECT * FROM complaints;
SELECT * FROM assignments;
SHOW CREATE TABLE assignments;

USE smartfix_db;

SELECT id, name, email, role, department_id, active FROM users;
SELECT id, title, status FROM complaints WHERE id = 1;

SELECT id, title, status, department_id FROM complaints;

SELECT * FROM complaint_history WHERE complaint_id = 3;

SELECT * FROM complaint_history WHERE complaint_id = 3 ORDER BY changed_at;
SELECT id, status, created_at, updated_at FROM complaints WHERE id = 4;

DESCRIBE feedback;

SELECT id, status, created_at, updated_at, resolved_at FROM complaints WHERE id = 4;

SELECT
    id,
    complaint_id,
    old_status,
    new_status,
    changed_by,
    remarks,
    changed_at
FROM complaint_history
WHERE complaint_id = 4
ORDER BY changed_at;


SELECT * FROM feedback WHERE id = 1;

SELECT id, name, email, password FROM users;
SELECT id, name, email, password, role, active FROM users WHERE email = 'teststudent@college.com';

SELECT id, title, created_by FROM complaints;
SELECT id, name, email, password FROM users;

SELECT id, name, email, role, active FROM users WHERE role = 'STAFF';

USE smartfix_db;

SELECT 
    u.id,
    u.name,
    u.email,
    u.role,
    u.department_id,
    d.name AS department_name
FROM users u
LEFT JOIN departments d
    ON u.department_id = d.id
WHERE u.email = 'amit@college.com';


SELECT
    c.id,
    c.title,
    c.status,
    c.priority,
    c.department_id,
    d.name AS department_name
FROM complaints c
JOIN departments d
    ON c.department_id = d.id
WHERE c.status = 'SUBMITTED'
ORDER BY c.id;




SELECT
    c.id,
    c.title,
    c.status,
    a.id AS assignment_id,
    a.staff_id
FROM complaints c
LEFT JOIN assignments a
    ON c.id = a.complaint_id
WHERE c.status = 'SUBMITTED';



SELECT *
FROM complaint_history
WHERE complaint_id = 7;

SELECT id, title, status, resolved_at, updated_at
FROM complaints
WHERE id = 7;


SELECT *
FROM complaint_history
WHERE complaint_id = 7
ORDER BY changed_at;

SELECT id, complaint_id, rating, comment
FROM feedback;

ALTER TABLE feedback
ADD COLUMN satisfied BOOLEAN NULL;

UPDATE feedback
SET satisfied = TRUE
WHERE id = 1;

ALTER TABLE feedback
MODIFY COLUMN satisfied BOOLEAN NOT NULL;

SELECT id, complaint_id, rating, comment, satisfied
FROM feedback;

SELECT id, status, resolved_at, updated_at
FROM complaints
WHERE id = 8;

UPDATE complaints
SET resolved_at = NULL
WHERE id = 8;

SELECT id, status, resolved_at
FROM complaints
WHERE id = 8;

SELECT
    id,
    old_status,
    new_status,
    changed_by,
    remarks,
    changed_at
FROM complaint_history
WHERE complaint_id = 8
ORDER BY changed_at ASC;

SELECT id, name, email, role, active
FROM users
WHERE role = 'STAFF';

UPDATE users
SET active = FALSE
WHERE id = 4;

UPDATE users
SET active = TRUE
WHERE id = 4;

SELECT *
FROM users
WHERE id = 4;

SELECT
    c.id AS complaint_id,
    c.title,
    c.status,
    u.name AS staff_name,
    u.email AS staff_email
FROM assignments a
JOIN complaints c ON a.complaint_id = c.id
JOIN users u ON a.staff_id = u.id
WHERE c.status IN ('ASSIGNED', 'REOPENED', 'IN_PROGRESS');

SELECT id, title, status
FROM complaints
WHERE id = 1;

SELECT *
FROM complaint_history
WHERE complaint_id = 1
ORDER BY created_at DESC;

SELECT *
FROM complaint_history
WHERE complaint_id = 1
ORDER BY created_at DESC;

DESCRIBE complaint_history;

SELECT *
FROM complaint_history
WHERE complaint_id = 1
ORDER BY changed_at DESC;

SELECT id, name, email, role
FROM users
WHERE role = 'STAFF';

SELECT id, status
FROM complaints
WHERE id = 1;

SELECT id, title, status
FROM complaints
WHERE status = 'SUBMITTED';

SELECT
    c.id,
    c.title,
    c.status,
    u.name AS staff_name,
    u.email AS staff_email
FROM complaints c
LEFT JOIN assignments a ON c.id = a.complaint_id
LEFT JOIN users u ON a.staff_id = u.id
WHERE c.id = 2;

SELECT
    c.id AS complaint_id,
    c.title,
    d.name AS complaint_department,
    d.id AS complaint_department_id
FROM complaints c
JOIN departments d ON c.department_id = d.id
WHERE c.id = 2;

SELECT
    id,
    name,
    email,
    department_id
FROM users
WHERE role = 'STAFF' AND active = 1;

SELECT id, name, email, department_id
FROM users
WHERE role = 'STAFF'
AND active = 1
AND department_id = 5;

SELECT id, title, status, department_id
FROM complaints
WHERE department_id = 3
AND status = 'SUBMITTED';

SELECT id, title, status, department_id
FROM complaints
WHERE department_id = 3;

select * from users;

UPDATE users
SET active = 1
WHERE id = 6;

SELECT id, name, role, active
FROM users
WHERE id = 6;

SELECT
    c.id,
    c.title,
    c.status,
    d.name AS department,
    d.id AS department_id
FROM complaints c
JOIN departments d ON c.department_id = d.id
WHERE c.status = 'SUBMITTED'
AND NOT EXISTS (
    SELECT 1
    FROM assignments a
    WHERE a.complaint_id = c.id
);

SELECT id, name, email, department_id, active
FROM users
WHERE role = 'STAFF'
AND department_id = 1
AND active = 1;

SELECT id, name, email, department_id, active
FROM users
WHERE role = 'STAFF'
AND active = 1;

SELECT
    id,
    complaint_id,
    old_status,
    new_status,
    changed_by,
    remarks,
    changed_at
FROM complaint_history
WHERE complaint_id = 10
ORDER BY changed_at ASC;


SELECT
    id,
    complaint_id,
    old_status,
    new_status,
    changed_by,
    remarks,
    changed_at
FROM complaint_history
WHERE complaint_id = 10
ORDER BY changed_at ASC;


SELECT
    id,
    complaint_id,
    old_status,
    new_status,
    changed_by,
    remarks,
    changed_at
FROM complaint_history
WHERE complaint_id = 10
ORDER BY changed_at ASC;


SELECT id, status, resolved_at, updated_at
FROM complaints
WHERE id = 11;

select * from departments;

SELECT * FROM users;
SELECT * FROM departments;
SELECT * FROM complaints;
SELECT * FROM assignments;
SELECT * FROM feedback;
SELECT * FROM complaint_history;

SHOW CREATE TABLE users;
SHOW COLUMNS FROM users;
SHOW INDEX FROM users;



SELECT
    c.id,
    c.title,
    c.status,
    c.created_by,
    c.department_id,
    (SELECT COUNT(*) FROM assignments a
     WHERE a.complaint_id = c.id) AS assignments,
    (SELECT COUNT(*) FROM complaint_history h
     WHERE h.complaint_id = c.id) AS history_records,
    (SELECT COUNT(*) FROM feedback f
     WHERE f.complaint_id = c.id) AS feedback_records
FROM complaints c
ORDER BY c.id;


SELECT id, title, description, location, priority, status
FROM complaints
ORDER BY id;

SELECT
    complaint_id,
    old_status,
    new_status,
    remarks,
    changed_at
FROM complaint_history
WHERE complaint_id IN (9, 10, 11, 12, 13)
ORDER BY complaint_id, changed_at;

UPDATE complaints
SET title = 'Computer not starting in Computer Lab 2',
    description = 'The desktop computer in Computer Lab 2 is not starting when the power button is pressed.'
WHERE id = 10;

UPDATE complaints
SET title = 'Recurring network connectivity issue in Lab 3',
    description = 'The computer in Lab 3 continues experiencing network connectivity problems even after the previous repair.'
WHERE id = 11;

UPDATE complaints
SET title = 'Mouse missing from Lab V12',
    description = 'A computer mouse is missing from the V12 building laboratory. A replacement is required for practical work.'
WHERE id = 12;

UPDATE complaints
SET title = 'Computer displaying blue screen error',
    description = 'The computer in the Database Lab is displaying a blue screen error and is not functioning properly.'
WHERE id = 13;

SELECT id, title, description, status
FROM complaints
ORDER BY id;


UPDATE complaints
SET title = 'Electrical socket not working in Room 101',
    description = 'The electrical socket near the classroom teaching desk is not supplying power.'
WHERE id = 9;

SELECT * FROM assignments ORDER BY id;
SELECT * FROM complaint_history ORDER BY id;

UPDATE complaint_history
SET remarks = CASE id
    WHEN 20 THEN 'Started diagnosing the computer startup issue.'
    WHEN 21 THEN 'Identified and resolved the computer startup problem. Tested successfully.'
    WHEN 24 THEN 'Started investigating the recurring network connectivity issue.'
    WHEN 25 THEN 'Network connectivity restored and tested successfully.'
    WHEN 27 THEN 'Resumed investigation after the complaint was reopened.'
    WHEN 28 THEN 'Resolved the recurring network issue and verified connectivity.'
END
WHERE id IN (20, 21, 24, 25, 27, 28);


SELECT id, complaint_id, from_status, to_status, remarks
FROM complaint_history
ORDER BY id;

select * from users;

UPDATE complaint_history
SET remarks = 'WiFi connection restored and tested successfully.'
WHERE id = 18;

USE smartfix_db;

SHOW TABLES LIKE 'password_reset_tokens';
SHOW CREATE TABLE password_reset_tokens;

SELECT
    u.id,
    u.name,
    u.email,
    u.role,
    d.name AS department,
    u.active
FROM users u
LEFT JOIN departments d
    ON u.department_id = d.id
WHERE u.role = 'STAFF'
ORDER BY u.id;