package com.edu.plataforma.repository;

import com.edu.plataforma.model.Progress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProgressRepository extends JpaRepository<Progress, Long> {
    Optional<Progress> findByUserIdAndLessonId(Long userId, Long lessonId);
    Optional<Progress> findByUserIdAndQuizId(Long userId, Long quizId);

    void deleteByLessonId(Long lessonId);
    void deleteByQuizId(Long quizId);

    /**
     * Finds progress records for a user by lesson IDs and quiz IDs in bulk,
     * avoiding N+1 queries when checking completion of multiple items.
     */
    @Query("SELECT p FROM Progress p WHERE p.user.id = :userId AND " +
           "((p.lesson.id IN :lessonIds) OR (p.quiz.id IN :quizIds))")
    List<Progress> findByUserIdAndItemIds(@Param("userId") Long userId,
                                          @Param("lessonIds") List<Long> lessonIds,
                                          @Param("quizIds") List<Long> quizIds);

    List<Progress> findByLesson_CourseIdOrQuiz_CourseId(Long lessonCourseId, Long quizCourseId);
}
