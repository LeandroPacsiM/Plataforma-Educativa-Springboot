package com.edu.plataforma.controller;

import com.edu.plataforma.dto.QuizRequest;
import com.edu.plataforma.model.Quiz;
import com.edu.plataforma.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping
    public List<Quiz> getAllQuizzes() {
        return quizService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Quiz> getQuizById(@PathVariable Long id) {
        return quizService.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    @PostMapping
    public Quiz createQuiz(@Valid @RequestBody QuizRequest request) {
        return quizService.save(request);
    }

    @PreAuthorize("hasRole('ADMIN') or (hasRole('TEACHER') and @courseServiceImpl.isOwnerOfQuiz(#id, authentication))")
    @PutMapping("/{id}")
    public ResponseEntity<Quiz> updateQuiz(@PathVariable Long id, @Valid @RequestBody QuizRequest request) {
        Quiz updatedQuiz = quizService.update(id, request);
        return updatedQuiz != null ? ResponseEntity.ok(updatedQuiz) : ResponseEntity.notFound().build();
    }

    @PreAuthorize("hasRole('ADMIN') or (hasRole('TEACHER') and @courseServiceImpl.isOwnerOfQuiz(#id, authentication))")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuiz(@PathVariable Long id) {
        return quizService.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}