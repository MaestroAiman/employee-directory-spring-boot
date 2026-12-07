package org.example.course.dao;

import org.example.course.entity.Employee;

import java.util.List;

public interface EmployeeDAO {
    void save(Employee employee);
    Employee findById(Integer id);
    List<Employee> findAll();
    List<Employee> findByLastName(String lastName);
    List<Employee> searchByName(String keyword);
    long count();

    Employee update(Employee employee);
    int updateAllLastName(String newLastName);

    boolean deleteById(int id);
    int deleteByLastName(String lastName);
}
