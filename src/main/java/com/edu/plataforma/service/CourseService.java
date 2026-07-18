package com.edu.plataforma.service;

import com.edu.plataforma.dto.CourseRequest;
import com.edu.plataforma.dto.CourseSummary;
import com.edu.plataforma.model.Course;
import com.edu.plataforma.model.Lesson;
import com.edu.plataforma.model.Quiz;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.Nullable;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service interface for course management operations.
 */
public interface CourseService {

    List<Course> findAll();

    Page<CourseSummary> findAll(Pageable pageable, @Nullable String search);

    Optional<Course> findById(Long id);

    List<Lesson> getLessonsByCourse(Long id);

    List<Quiz> getQuizzesByCourse(Long id);

    Map<String, Object> getCourseDetailData(Long id, Authentication auth);

    Map<String, Object> getLessonViewData(Long courseId, Long lessonId, Authentication auth);

    Map<String, Object> getQuizViewData(Long courseId, Long quizId, Authentication auth);

    Optional<Quiz> findQuizById(Long id);

    Course save(CourseRequest request, Authentication auth);

    Course update(Long id, CourseRequest request);

    boolean delete(Long id);

    boolean isOwner(Long courseId, Authentication auth);

    boolean isOwnerOfLesson(Long lessonId, Authentication auth);

    boolean isOwnerOfQuiz(Long quizId, Authentication auth);
}
