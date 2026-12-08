package org.example.course.service;

import org.example.course.dto.SkillResponse;

import java.util.List;

public interface SkillService {

    List<SkillResponse> findAll();
}
