CREATE TABLE department (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(45) NOT NULL,
    CONSTRAINT uq_department_name UNIQUE (name)
);

CREATE TABLE skill (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(45) NOT NULL,
    CONSTRAINT uq_skill_name UNIQUE (name)
);

CREATE TABLE employee_profile (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    phone     VARCHAR(20),
    job_title VARCHAR(45)
);

CREATE TABLE employee_skill (
    employee_id INT NOT NULL,
    skill_id    INT NOT NULL,
    PRIMARY KEY (employee_id, skill_id),
    CONSTRAINT fk_employee_skill_employee FOREIGN KEY (employee_id) REFERENCES employee (id),
    CONSTRAINT fk_employee_skill_skill FOREIGN KEY (skill_id) REFERENCES skill (id)
);

ALTER TABLE employee
    ADD COLUMN department_id INT NULL,
    ADD CONSTRAINT fk_employee_department FOREIGN KEY (department_id) REFERENCES department (id),
    ADD COLUMN profile_id INT NULL,
    ADD CONSTRAINT uq_employee_profile UNIQUE (profile_id),
    ADD CONSTRAINT fk_employee_profile FOREIGN KEY (profile_id) REFERENCES employee_profile (id);
