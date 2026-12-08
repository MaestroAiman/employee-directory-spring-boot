package org.example.course.service;

import org.example.course.dto.SkillResponse;
import org.example.course.repository.SkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Service en lecture seule : les competences sont des donnees de reference, jamais modifiees par l'application.
@Service
@Transactional(readOnly = true)
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;

    public SkillServiceImpl(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public List<SkillResponse> findAll() {
        return skillRepository.findAllByOrderByNameAsc().stream()
                .map(skill -> new SkillResponse(skill.getId(), skill.getName()))
                .toList();
    }
}
