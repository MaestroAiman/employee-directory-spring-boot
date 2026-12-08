package org.example.course.repository;

import org.example.course.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    List<Employee> findAllByOrderByLastNameAscFirstNameAsc();

    @Query("SELECT e FROM Employee e"
            + " WHERE LOWER(e.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))"
            + " OR LOWER(e.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))"
            + " ORDER BY e.lastName ASC, e.firstName ASC")
    List<Employee> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT DISTINCT e FROM Employee e"
            + " LEFT JOIN FETCH e.department"
            + " LEFT JOIN FETCH e.profile"
            + " LEFT JOIN FETCH e.skills"
            + " ORDER BY e.lastName ASC, e.firstName ASC")
    List<Employee> findAllWithAssociations();

    @Query("SELECT DISTINCT e FROM Employee e"
            + " LEFT JOIN FETCH e.department"
            + " LEFT JOIN FETCH e.profile"
            + " LEFT JOIN FETCH e.skills"
            + " WHERE LOWER(e.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))"
            + " OR LOWER(e.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))"
            + " ORDER BY e.lastName ASC, e.firstName ASC")
    List<Employee> searchWithAssociations(@Param("keyword") String keyword);
}
