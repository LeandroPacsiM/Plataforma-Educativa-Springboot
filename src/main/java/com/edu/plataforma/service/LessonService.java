package com.edu.plataforma.service;

import com.edu.plataforma.dto.LessonRequest;
import com.edu.plataforma.model.Lesson;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for lesson management operations.
 */
public interface LessonService {

    List<Lesson> findAll();

    Optional<Lesson> findById(Long id);

    Lesson save(LessonRequest request);

    Lesson update(Long id, LessonRequest request);

    boolean delete(Long id);
}
