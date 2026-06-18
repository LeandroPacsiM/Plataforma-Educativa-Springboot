package com.edu.plataforma.service;

import com.edu.plataforma.event.CourseCompletionEvent;
import com.edu.plataforma.model.*;
import com.edu.plataforma.repository.ProgressRepository;
import com.edu.plataforma.util.SecurityUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of {@link ProgressService} for progress tracking operations.
 */
@Service
public class ProgressServiceImpl implements ProgressService {

    private final ProgressRepository progressRepository;
    private final UserService userService;
    private final CourseService courseService;
    private final SecurityUtils securityUtils;
    private final ApplicationEventPublisher eventPublisher;

    public ProgressServiceImpl(ProgressRepository progressRepository, UserService userService,
                               CourseService courseService, SecurityUtils securityUtils,
                               ApplicationEventPublisher eventPublisher) {
        this.progressRepository = progressRepository;
        this.userService = userService;
        this.courseService = courseService;
        this.securityUtils = securityUtils;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public List<Progress> findAll() {
        return progressRepository.findAll();
    }

    @Override
    public Optional<Progress> findById(Long id) {
        return progressRepository.findById(id);
    }

    @Override
    public Map<String, Object> getProgressData(Authentication auth) {
        Map<String, Object> data = new HashMap<>();
        boolean isAuthenticated = auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName());

        if (!isAuthenticated) {
            data.put("courses", Collections.emptyList());
            data.put("overallPercent", 0);
            data.put("coursesInProgress", 0);
            data.put("coursesCompleted", 0);
            return data;
        }

        String email = securityUtils.getEmailFromAuth(auth);
        User user = userService.findByEmail(email).orElse(null);
        if (user == null) {
            data.put("courses", Collections.emptyList());
            data.put("overallPercent", 0);
            data.put("coursesInProgress", 0);
            data.put("coursesCompleted", 0);
            return data;
        }

        List<Progress> progresses = userService.getProgressByUser(user.getId());
        if (progresses == null) progresses = Collections.emptyList();

        Map<Course, List<Progress>> progressByCourse = progresses.stream()
                .filter(p -> (p.getLesson() != null && p.getLesson().getCourse() != null) || (p.getQuiz() != null && p.getQuiz().getCourse() != null))
                .collect(Collectors.groupingBy(p -> p.getLesson() != null ? p.getLesson().getCourse() : p.getQuiz().getCourse()));

        List<Map<String, Object>> courseProgressList = new ArrayList<>();
        int overallCompleted = 0;
        int overallTotal = 0;

        for (Map.Entry<Course, List<Progress>> entry : progressByCourse.entrySet()) {
            Course c = entry.getKey();
            List<Lesson> courseLessons = courseService.getLessonsByCourse(c.getId());
            List<Quiz> courseQuizzes = courseService.getQuizzesByCourse(c.getId());
            if (courseLessons == null) courseLessons = Collections.emptyList();
            if (courseQuizzes == null) courseQuizzes = Collections.emptyList();

            int totalItems = courseLessons.size() + courseQuizzes.size();
            long completedCount = entry.getValue().stream().filter(p -> Boolean.TRUE.equals(p.getCompleted())).count();
            int percent = totalItems == 0 ? 0 : (int) Math.round((completedCount * 100.0) / totalItems);

            overallCompleted += completedCount;
            overallTotal += totalItems;

            List<Long> completedIds = entry.getValue().stream()
                    .filter(p -> Boolean.TRUE.equals(p.getCompleted()) && p.getLesson() != null && p.getLesson().getId() != null)
                    .map(p -> p.getLesson().getId())
                    .distinct()
                    .collect(Collectors.toList());

            List<Long> completedQuizIds = entry.getValue().stream()
                    .filter(p -> Boolean.TRUE.equals(p.getCompleted()) && p.getQuiz() != null && p.getQuiz().getId() != null)
                    .map(p -> p.getQuiz().getId())
                    .distinct()
                    .collect(Collectors.toList());

            Map<String, Object> courseData = new HashMap<>();
            courseData.put("course", c);
            courseData.put("progressPercent", percent);
            courseData.put("completedCount", (int) completedCount);
            courseData.put("totalCount", totalItems);
            courseData.put("progresses", entry.getValue());
            courseData.put("completedLessonIds", completedIds);
            courseData.put("completedQuizIds", completedQuizIds);
            courseData.put("lessons", courseLessons);
            courseData.put("quizzes", courseQuizzes);
            courseProgressList.add(courseData);
        }

        int overallPercent = overallTotal == 0 ? 0 : (int) Math.round((overallCompleted * 100.0) / overallTotal);
        int coursesInProgress = (int) courseProgressList.stream().filter(cp -> {
            int pct = (int) cp.get("progressPercent");
            return pct > 0 && pct < 100;
        }).count();
        int coursesCompletedVal = (int) courseProgressList.stream().filter(cp -> (int) cp.get("progressPercent") >= 100).count();

        data.put("courses", courseProgressList);
        data.put("overallPercent", overallPercent);
        data.put("coursesInProgress", coursesInProgress);
        data.put("coursesCompleted", coursesCompletedVal);
        return data;
    }

    @Override
    public Progress markLessonComplete(User user, Lesson lesson) {
        Optional<Progress> existing = progressRepository.findByUserIdAndLessonId(user.getId(), lesson.getId());
        Progress saved;
        if (existing.isPresent()) {
            Progress p = existing.get();
            p.setCompleted(true);
            p.setCompletionDate(java.time.LocalDateTime.now());
            saved = progressRepository.save(p);
        } else {
            Progress progress = new Progress();
            progress.setUser(user);
            progress.setLesson(lesson);
            progress.setCompleted(true);
            progress.setCompletionDate(java.time.LocalDateTime.now());
            saved = progressRepository.save(progress);
        }

        // Auto-issue certificate if all items for the course are completed
        autoIssueCertificateIfComplete(user, lesson.getCourse());

        return saved;
    }

    @Override
    public Progress markQuizComplete(User user, Quiz quiz) {
        Optional<Progress> existing = progressRepository.findByUserIdAndQuizId(user.getId(), quiz.getId());
        Progress saved;
        if (existing.isPresent()) {
            Progress p = existing.get();
            p.setCompleted(true);
            p.setCompletionDate(java.time.LocalDateTime.now());
            saved = progressRepository.save(p);
        } else {
            Progress progress = new Progress();
            progress.setUser(user);
            progress.setQuiz(quiz);
            progress.setCompleted(true);
            progress.setCompletionDate(java.time.LocalDateTime.now());
            saved = progressRepository.save(progress);
        }

        // Auto-issue certificate if all items for the course are completed
        autoIssueCertificateIfComplete(user, quiz.getCourse());

        return saved;
    }

    /**
     * Checks if all lessons and quizzes for the course are completed by the user,
     * and publishes a {@link CourseCompletionEvent} if so.
     * CertificateService listens for this event to generate the certificate.
     */
    private void autoIssueCertificateIfComplete(User user, Course course) {
        if (course == null) return;

        int completedCount = countCompletedItems(user.getId(), course);
        int totalItems = getTotalItemsForCourse(course);

        if (totalItems > 0 && completedCount >= totalItems) {
            eventPublisher.publishEvent(new CourseCompletionEvent(this, user, course));
        }
    }

    /**
     * Returns the total number of items (lessons + quizzes) for a course.
     */
    private int getTotalItemsForCourse(Course course) {
        List<Lesson> courseLessons = courseService.getLessonsByCourse(course.getId());
        List<Quiz> courseQuizzes = courseService.getQuizzesByCourse(course.getId());
        if (courseLessons == null) courseLessons = Collections.emptyList();
        if (courseQuizzes == null) courseQuizzes = Collections.emptyList();
        return courseLessons.size() + courseQuizzes.size();
    }

    @Override
    public int countCompletedItems(Long userId, Course course) {
        List<Lesson> courseLessons = courseService.getLessonsByCourse(course.getId());
        List<Quiz> courseQuizzes = courseService.getQuizzesByCourse(course.getId());
        if (courseLessons == null) courseLessons = Collections.emptyList();
        if (courseQuizzes == null) courseQuizzes = Collections.emptyList();

        List<Long> lessonIds = courseLessons.stream().map(Lesson::getId).toList();
        List<Long> quizIds = courseQuizzes.stream().map(Quiz::getId).toList();

        if (lessonIds.isEmpty() && quizIds.isEmpty()) return 0;

        List<Progress> completed = progressRepository.findByUserIdAndItemIds(
                userId, lessonIds, quizIds);

        return (int) completed.stream()
                .filter(p -> Boolean.TRUE.equals(p.getCompleted()))
                .count();
    }

    @Override
    public Progress save(Progress progress) {
        return progressRepository.save(progress);
    }

    @Override
    public Progress update(Long id, Progress progressDetails) {
        return progressRepository.findById(id).map(progress -> {
            progress.setUser(progressDetails.getUser());
            progress.setLesson(progressDetails.getLesson());
            progress.setCompleted(progressDetails.getCompleted());
            progress.setCompletionDate(progressDetails.getCompletionDate());
            return progressRepository.save(progress);
        }).orElse(null);
    }

    @Override
    public boolean delete(Long id) {
        if (progressRepository.existsById(id)) {
            progressRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
