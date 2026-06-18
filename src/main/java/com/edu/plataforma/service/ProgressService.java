package com.edu.plataforma.service;

import com.edu.plataforma.model.*;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service interface for progress tracking operations.
 */
public interface ProgressService {

    List<Progress> findAll();

    Optional<Progress> findById(Long id);

    Map<String, Object> getProgressData(Authentication auth);

    Progress markLessonComplete(User user, Lesson lesson);

    Progress markQuizComplete(User user, Quiz quiz);

    int countCompletedItems(Long userId, Course course);

    Progress save(Progress progress);

    Progress update(Long id, Progress progressDetails);

    boolean delete(Long id);
}
