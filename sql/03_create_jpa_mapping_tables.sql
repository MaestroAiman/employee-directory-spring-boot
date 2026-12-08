-- Section 9 : mappings JPA avances. A executer manuellement sur la base employee_directory
-- (ddl-auto reste "validate"), apres les scripts 01 et 02.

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

-- Cle primaire composite (employee_id, skill_id) : un employe ne peut avoir la meme competence qu'une fois.
CREATE TABLE employee_skill (
    employee_id INT NOT NULL,
    skill_id    INT NOT NULL,
    PRIMARY KEY (employee_id, skill_id),
    CONSTRAINT fk_employee_skill_employee FOREIGN KEY (employee_id) REFERENCES employee (id),
    CONSTRAINT fk_employee_skill_skill FOREIGN KEY (skill_id) REFERENCES skill (id)
);

-- department_id : plusieurs employes peuvent partager un departement, nullable (tous n'en ont pas forcement un).
-- profile_id : relation 1-1, UNIQUE cote employee car c'est lui le proprietaire de la relation (section 9).
ALTER TABLE employee
    ADD COLUMN department_id INT NULL,
    ADD CONSTRAINT fk_employee_department FOREIGN KEY (department_id) REFERENCES department (id),
    ADD COLUMN profile_id INT NULL,
    ADD CONSTRAINT uq_employee_profile UNIQUE (profile_id),
    ADD CONSTRAINT fk_employee_profile FOREIGN KEY (profile_id) REFERENCES employee_profile (id);
