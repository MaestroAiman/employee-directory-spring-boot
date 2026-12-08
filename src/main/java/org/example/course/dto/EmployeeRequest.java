package org.example.course.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.Set;

// Donnees envoyees par le client pour creer ou modifier un employe : pas d'id, gere par la base.
// Les tailles maximales suivent la convention habituelle de ce cours (VARCHAR(45) pour les noms,
// VARCHAR(100) pour l'email) : aucun script SQL de la table employee n'est present dans le depot pour le confirmer.
public class EmployeeRequest {

    @NotBlank(message = "Le prenom est obligatoire")
    @Size(max = 45, message = "Le prenom ne doit pas depasser 45 caracteres")
    private String firstName;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 45, message = "Le nom ne doit pas depasser 45 caracteres")
    private String lastName;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email doit etre valide")
    @Size(max = 100, message = "L'email ne doit pas depasser 100 caracteres")
    private String email;

    // Section 9 : associations optionnelles, pas de validation dessus (un employe peut n'avoir ni
    // departement, ni competence, ni telephone/poste).
    private Integer departmentId;
    private Set<Integer> skillIds = new HashSet<>();
    private String phone;
    private String jobTitle;

    public EmployeeRequest() {}

    public EmployeeRequest(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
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

    public Integer getDepartmentId() {
        return departmentId;
    }
    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public Set<Integer> getSkillIds() {
        return skillIds;
    }
    public void setSkillIds(Set<Integer> skillIds) {
        this.skillIds = skillIds;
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
}
