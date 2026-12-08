package org.example.course.repository;

import org.example.course.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    // Nom de methode derive par Spring Data : remplace le tri de l'ancien EmployeeDAO.findAll().
    List<Employee> findAllByOrderByLastNameAscFirstNameAsc();

    // Recherche "contient", insensible a la casse, sur le prenom ou le nom (section 7).
    // Une requete JPQL explicite est plus claire ici qu'un nom de methode derivee a rallonge.
    @Query("SELECT e FROM Employee e"
            + " WHERE LOWER(e.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))"
            + " OR LOWER(e.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))"
            + " ORDER BY e.lastName ASC, e.firstName ASC")
    List<Employee> searchByKeyword(@Param("keyword") String keyword);

    // Correctif du probleme N+1 (section 9) : un seul aller-retour vers la base charge
    // aussi department, profile et skills. DISTINCT evite les doublons introduits par la
    // jointure sur la collection skills (une ligne par competence sans lui).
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
