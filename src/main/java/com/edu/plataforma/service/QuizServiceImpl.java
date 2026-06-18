package com.edu.plataforma.service;

import com.edu.plataforma.dto.QuizRequest;
import com.edu.plataforma.model.Course;
import com.edu.plataforma.model.Quiz;
import com.edu.plataforma.repository.CourseRepository;
import com.edu.plataforma.repository.ProgressRepository;
import com.edu.plataforma.repository.QuizRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of {@link QuizService} for quiz management operations.
 */
@Service
public class QuizServiceImpl implements QuizService {

    private final QuizRepository quizRepository;
    private final CourseRepository courseRepository;
    private final ProgressRepository progressRepository;

    public QuizServiceImpl(QuizRepository quizRepository, CourseRepository courseRepository,
                           ProgressRepository progressRepository) {
        this.quizRepository = quizRepository;
        this.courseRepository = courseRepository;
        this.progressRepository = progressRepository;
    }

    @Override
    public List<Quiz> findAll() {
        return quizRepository.findAll();
    }

    @Override
    public Optional<Quiz> findById(Long id) {
        return quizRepository.findById(id);
    }

    @Override
    public Quiz save(QuizRequest request) {
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new RuntimeException("Course not found: " + request.getCourseId()));
        Quiz quiz = new Quiz();
        quiz.setQuestion(request.getQuestion());
        quiz.setOptionA(request.getOptionA());
        quiz.setOptionB(request.getOptionB());
        quiz.setOptionC(request.getOptionC());
        quiz.setCorrectAnswer(request.getCorrectAnswer());
        quiz.setCourse(course);
        return quizRepository.save(quiz);
    }

    @Override
    public Quiz update(Long id, QuizRequest request) {
        return quizRepository.findById(id).map(quiz -> {
            quiz.setQuestion(request.getQuestion());
            quiz.setOptionA(request.getOptionA());
            quiz.setOptionB(request.getOptionB());
            quiz.setOptionC(request.getOptionC());
            quiz.setCorrectAnswer(request.getCorrectAnswer());
            if (request.getCourseId() != null && !request.getCourseId().equals(quiz.getCourse().getId())) {
                Course course = courseRepository.findById(request.getCourseId())
                        .orElseThrow(() -> new RuntimeException("Course not found: " + request.getCourseId()));
                quiz.setCourse(course);
            }
            return quizRepository.save(quiz);
        }).orElse(null);
    }

    @Override
    public boolean delete(Long id) {
        if (quizRepository.existsById(id)) {
            progressRepository.deleteByQuizId(id);
            quizRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
