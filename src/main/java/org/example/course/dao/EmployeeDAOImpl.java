package org.example.course.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.example.course.entity.Employee;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class EmployeeDAOImpl implements EmployeeDAO {
    private final EntityManager entityManager;

    public EmployeeDAOImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public void save(Employee employee) {
        entityManager.persist(employee);
    }

    @Override
    public Employee findById(Integer id) {
        return entityManager.find(Employee.class, id);
    }

    @Override
    public List<Employee> findAll() {
        TypedQuery<Employee> query = entityManager.createQuery("SELECT e FROM Employee e ORDER BY e.lastName ASC, e.firstName ASC ", Employee.class);
        return query.getResultList();
    }

    @Override
    public List<Employee> findByLastName(String lastName) {
        TypedQuery<Employee> query = entityManager.createQuery("SELECT e FROM Employee e WHERE e.lastName= :lastName"
                + " ORDER BY e.firstName ASC", Employee.class)
                .setParameter("lastName", lastName);
        return query.getResultList();
    }

    @Override
    public List<Employee> searchByName(String keyword) {
        String clean = (keyword == null) ? "" : keyword.trim().toLowerCase();
        TypedQuery<Employee> query = entityManager.createQuery(
                "SELECT e FROM Employee e"
                        + " WHERE LOWER(e.lastName) LIKE :pattern OR LOWER(e.firstName) LIKE :pattern"
                + " ORDER BY e.lastName ASC, e.firstName ASC"
                , Employee.class).setParameter("pattern", "%" + clean + "%");
        return query.getResultList();
    }

    @Override
    public long count() {
        TypedQuery<Long> query = entityManager.createQuery("SELECT count(e) FROM Employee e", Long.class);
        return query.getSingleResult();
    }

    @Override
    @Transactional
    public Employee update(Employee employee) {
        return entityManager.merge(employee);
    }

    @Override
    @Transactional
    public int updateAllLastName(String newLastName) {
        return entityManager.createQuery("UPDATE Employee e SET e.lastName = :lastName")
                .setParameter("lastName", newLastName)
                .executeUpdate();
    }

    @Override
    @Transactional
    public boolean deleteById(int id) {
        Employee employee = entityManager.find(Employee.class, id);
        if(employee == null) {
            return false;
        }
        entityManager.remove(employee);
        return true;
    }

    @Override
    @Transactional
    public int deleteByLastName(String lastName) {
        return entityManager
                .createQuery("DELETE FROM Employee e WHERE e.lastName = :lastName ")
                .setParameter("lastName", lastName)
                .executeUpdate();

    }
}
