package org.example.course.repository;

import org.example.course.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    // Nom de methode derive par Spring Data : remplace le tri de l'ancien EmployeeDAO.findAll().
    List<Employee> findAllByOrderByLastNameAscFirstNameAsc();
}
