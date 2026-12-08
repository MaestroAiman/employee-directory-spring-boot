package org.example.course.entity;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "skill")
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "name")
    private String name;

    public Skill() {}

    public Skill(String name) {
        this.name = name;
    }

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    // Cle naturelle : "name" est UNIQUE en base, donc deux Skill avec le meme nom representent la meme
    // competence, meme si l'un vient d'une requete et l'autre a ete recharge independamment (deux ids
    // differents dans une session Hibernate differente ne devraient pas se produire ici, mais egaler sur
    // l'id seul casserait equals() pour une instance pas encore persistee, sans id).
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Skill other)) return false;
        return Objects.equals(name, other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
