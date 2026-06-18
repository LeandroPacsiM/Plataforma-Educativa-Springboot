package com.edu.plataforma.controller;

import com.edu.plataforma.dto.LessonRequest;
import com.edu.plataforma.model.Lesson;
import com.edu.plataforma.service.LessonService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping
    public List<Lesson> getAllLessons() {
        return lessonService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Lesson> getLessonById(@PathVariable Long id) {
        return lessonService.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    @PostMapping
    public Lesson createLesson(@Valid @RequestBody LessonRequest request) {
        return lessonService.save(request);
    }

    @PreAuthorize("hasRole('ADMIN') or (hasRole('TEACHER') and @courseServiceImpl.isOwnerOfLesson(#id, authentication))")
    @PutMapping("/{id}")
    public ResponseEntity<Lesson> updateLesson(@PathVariable Long id, @Valid @RequestBody LessonRequest request) {
        Lesson updatedLesson = lessonService.update(id, request);
        return updatedLesson != null ? ResponseEntity.ok(updatedLesson) : ResponseEntity.notFound().build();
    }

    @PreAuthorize("hasRole('ADMIN') or (hasRole('TEACHER') and @courseServiceImpl.isOwnerOfLesson(#id, authentication))")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id) {
        return lessonService.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}