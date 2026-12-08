package org.example.course.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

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
}
