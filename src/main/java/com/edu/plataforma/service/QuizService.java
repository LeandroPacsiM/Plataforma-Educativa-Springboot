package com.edu.plataforma.service;

import com.edu.plataforma.dto.QuizRequest;
import com.edu.plataforma.model.Quiz;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for quiz management operations.
 */
public interface QuizService {

    List<Quiz> findAll();

    Optional<Quiz> findById(Long id);

    Quiz save(QuizRequest request);

    Quiz update(Long id, QuizRequest request);

    boolean delete(Long id);
}
