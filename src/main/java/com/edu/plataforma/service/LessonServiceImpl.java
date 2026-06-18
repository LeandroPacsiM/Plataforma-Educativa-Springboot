package com.edu.plataforma.service;

import com.edu.plataforma.dto.LessonRequest;
import com.edu.plataforma.model.Course;
import com.edu.plataforma.model.Lesson;
import com.edu.plataforma.repository.CourseRepository;
import com.edu.plataforma.repository.LessonRepository;
import com.edu.plataforma.repository.ProgressRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of {@link LessonService} for lesson management operations.
 */
@Service
public class LessonServiceImpl implements LessonService {

    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;
    private final ProgressRepository progressRepository;

    public LessonServiceImpl(LessonRepository lessonRepository, CourseRepository courseRepository,
                             ProgressRepository progressRepository) {
        this.lessonRepository = lessonRepository;
        this.courseRepository = courseRepository;
        this.progressRepository = progressRepository;
    }

    @Override
    public List<Lesson> findAll() {
        return lessonRepository.findAll();
    }

    @Override
    public Optional<Lesson> findById(Long id) {
        return lessonRepository.findById(id);
    }

    @Override
    public Lesson save(LessonRequest request) {
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new RuntimeException("Course not found: " + request.getCourseId()));
        Lesson lesson = new Lesson();
        lesson.setTitle(request.getTitle());
        lesson.setContent(request.getContent());
        lesson.setType(request.getType());
        lesson.setCourse(course);
        return lessonRepository.save(lesson);
    }

    @Override
    public Lesson update(Long id, LessonRequest request) {
        return lessonRepository.findById(id).map(lesson -> {
            lesson.setTitle(request.getTitle());
            lesson.setContent(request.getContent());
            lesson.setType(request.getType());
            if (request.getCourseId() != null && !request.getCourseId().equals(lesson.getCourse().getId())) {
                Course course = courseRepository.findById(request.getCourseId())
                        .orElseThrow(() -> new RuntimeException("Course not found: " + request.getCourseId()));
                lesson.setCourse(course);
            }
            return lessonRepository.save(lesson);
        }).orElse(null);
    }

    @Override
    public boolean delete(Long id) {
        if (lessonRepository.existsById(id)) {
            progressRepository.deleteByLessonId(id);
            lessonRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
