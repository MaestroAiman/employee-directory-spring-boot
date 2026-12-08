package org.example.course.dto;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

// Donnees renvoyees au client : jamais l'entite Employee directement.
public class EmployeeResponse {

    private Integer id;
    private String firstName;
    private String lastName;
    private String email;
    private DepartmentResponse department;
    private Set<SkillResponse> skills = new HashSet<>();
    private String phone;
    private String jobTitle;

    public EmployeeResponse() {}

    public EmployeeResponse(Integer id, String firstName, String lastName, String email) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public DepartmentResponse getDepartment() {
        return department;
    }
    public void setDepartment(DepartmentResponse department) {
        this.department = department;
    }

    public Set<SkillResponse> getSkills() {
        return skills;
    }
    public void setSkills(Set<SkillResponse> skills) {
        this.skills = skills;
    }

    public String getPhone() {
        return phone;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getJobTitle() {
        return jobTitle;
    }
    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EmployeeResponse other)) return false;
        return Objects.equals(id, other.id)
                && Objects.equals(firstName, other.firstName)
                && Objects.equals(lastName, other.lastName)
                && Objects.equals(email, other.email)
                && Objects.equals(phone, other.phone)
                && Objects.equals(jobTitle, other.jobTitle)
                && Objects.equals(department, other.department)
                && Objects.equals(skills, other.skills);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, firstName, lastName, email, phone, jobTitle, department, skills);
    }
}
