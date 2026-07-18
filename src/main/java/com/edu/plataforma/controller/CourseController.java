package com.edu.plataforma.controller;

import com.edu.plataforma.dto.CourseRequest;
import com.edu.plataforma.dto.CourseSummary;
import com.edu.plataforma.model.Course;
import com.edu.plataforma.model.Lesson;
import com.edu.plataforma.model.Quiz;
import com.edu.plataforma.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public Page<CourseSummary> getAllCourses(
            @PageableDefault(size = 8, sort = "id") Pageable pageable,
            @RequestParam(required = false) String search) {
        return courseService.findAll(pageable, search);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable Long id) {
        return courseService.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/lessons")
    public ResponseEntity<List<Lesson>> getLessonsByCourse(@PathVariable Long id) {
        List<Lesson> lessons = courseService.getLessonsByCourse(id);
        return lessons != null ? ResponseEntity.ok(lessons) : ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/quizzes")
    public ResponseEntity<List<Quiz>> getQuizzesByCourse(@PathVariable Long id) {
        List<Quiz> quizzes = courseService.getQuizzesByCourse(id);
        return quizzes != null ? ResponseEntity.ok(quizzes) : ResponseEntity.notFound().build();
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    @PostMapping
    public Course createCourse(@Valid @RequestBody CourseRequest request, Authentication auth) {
        return courseService.save(request, auth);
    }

    @PreAuthorize("hasRole('ADMIN') or (hasRole('TEACHER') and @courseServiceImpl.isOwner(#id, authentication))")
    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourse(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        Course updatedCourse = courseService.update(id, request);
        return updatedCourse != null ? ResponseEntity.ok(updatedCourse) : ResponseEntity.notFound().build();
    }

    @PreAuthorize("hasRole('ADMIN') or (hasRole('TEACHER') and @courseServiceImpl.isOwner(#id, authentication))")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        return courseService.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}