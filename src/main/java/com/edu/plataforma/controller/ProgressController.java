package com.edu.plataforma.controller;

import com.edu.plataforma.model.*;
import com.edu.plataforma.service.*;
import com.edu.plataforma.util.SecurityUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    private final ProgressService progressService;
    private final UserService userService;
    private final LessonService lessonService;
    private final CourseService courseService;
    private final SecurityUtils securityUtils;

    public ProgressController(ProgressService progressService, UserService userService,
                              LessonService lessonService, CourseService courseService,
                              SecurityUtils securityUtils) {
        this.progressService = progressService;
        this.userService = userService;
        this.lessonService = lessonService;
        this.courseService = courseService;
        this.securityUtils = securityUtils;
    }

    @PostMapping("/complete")
    public ResponseEntity<Map<String, Object>> markComplete(
            @RequestParam(required = false) Long lessonId,
            @RequestParam(required = false) Long quizId,
            Authentication auth) {
        Map<String, Object> response = new HashMap<>();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            response.put("success", false);
            response.put("message", "No autenticado");
            return ResponseEntity.status(401).body(response);
        }
        String email = securityUtils.getEmailFromAuth(auth);
        User user = userService.findByEmail(email).orElse(null);
        if (user == null) {
            response.put("success", false);
            response.put("message", "Usuario no encontrado");
            return ResponseEntity.status(404).body(response);
        }

        if (lessonId != null) {
            Lesson lesson = lessonService.findById(lessonId).orElse(null);
            if (lesson != null) {
                progressService.markLessonComplete(user, lesson);
            }
        } else if (quizId != null) {
            Quiz quiz = courseService.findQuizById(quizId).orElse(null);
            if (quiz != null) {
                progressService.markQuizComplete(user, quiz);
            }
        } else {
            response.put("success", false);
            response.put("message", "Se requiere lessonId o quizId");
            return ResponseEntity.badRequest().body(response);
        }

        response.put("success", true);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public List<Progress> getAllProgress() {
        return progressService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Progress> getProgressById(@PathVariable Long id) {
        return progressService.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Progress createProgress(@RequestBody Progress progress) {
        return progressService.save(progress);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Progress> updateProgress(@PathVariable Long id, @RequestBody Progress progressDetails) {
        Progress updatedProgress = progressService.update(id, progressDetails);
        return updatedProgress != null ? ResponseEntity.ok(updatedProgress) : ResponseEntity.notFound().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProgress(@PathVariable Long id) {
        return progressService.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}