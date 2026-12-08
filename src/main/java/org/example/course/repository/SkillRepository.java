package org.example.course.repository;

import org.example.course.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkillRepository extends JpaRepository<Skill, Integer> {

    List<Skill> findAllByOrderByNameAsc();
}
