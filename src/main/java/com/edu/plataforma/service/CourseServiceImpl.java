package com.edu.plataforma.service;

import com.edu.plataforma.dto.AuthorSummary;
import com.edu.plataforma.dto.CourseRequest;
import com.edu.plataforma.dto.CourseSummary;
import com.edu.plataforma.model.*;
import com.edu.plataforma.repository.CourseRepository;
import com.edu.plataforma.repository.ProgressRepository;
import com.edu.plataforma.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of {@link CourseService} for course management operations.
 */
@Service
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final UserService userService;
    private final LessonService lessonService;
    private final QuizService quizService;
    private final SecurityUtils securityUtils;
    private final ProgressRepository progressRepository;

    public CourseServiceImpl(CourseRepository courseRepository, UserService userService,
                             LessonService lessonService, QuizService quizService,
                             SecurityUtils securityUtils, ProgressRepository progressRepository) {
        this.courseRepository = courseRepository;
        this.userService = userService;
        this.lessonService = lessonService;
        this.quizService = quizService;
        this.securityUtils = securityUtils;
        this.progressRepository = progressRepository;
    }

    @Override
    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    @Override
    public Page<CourseSummary> findAll(Pageable pageable, @Nullable String search) {
        Page<Course> coursePage;
        if (search != null && !search.trim().isEmpty()) {
            coursePage = courseRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    search.trim(), search.trim(), pageable);
        } else {
            coursePage = courseRepository.findAll(pageable);
        }
        return coursePage.map(this::toSummary);
    }

    private CourseSummary toSummary(Course course) {
        CourseSummary summary = new CourseSummary();
        summary.setId(course.getId());
        summary.setTitle(course.getTitle());
        summary.setDescription(course.getDescription());
        summary.setImageUrl(course.getImageUrl());
        summary.setPrice(course.getPrice());
        summary.setLessonCount(course.getLessons() != null ? course.getLessons().size() : 0);
        summary.setQuizCount(course.getQuizzes() != null ? course.getQuizzes().size() : 0);
        if (course.getAuthor() != null) {
            AuthorSummary author = new AuthorSummary();
            author.setId(course.getAuthor().getId());
            author.setName(course.getAuthor().getName());
            summary.setAuthor(author);
        }
        return summary;
    }

    @Override
    public Optional<Course> findById(Long id) {
        return courseRepository.findById(id);
    }

    @Override
    public List<Lesson> getLessonsByCourse(Long id) {
        return courseRepository.findById(id).map(Course::getLessons).orElse(null);
    }

    @Override
    public List<Quiz> getQuizzesByCourse(Long id) {
        return courseRepository.findById(id).map(Course::getQuizzes).orElse(null);
    }

    @Override
    public Map<String, Object> getCourseDetailData(Long id, Authentication auth) {
        Map<String, Object> data = new HashMap<>();
        Optional<Course> courseOpt = findById(id);

        if (courseOpt.isEmpty()) {
            return Collections.emptyMap();
        }

        Course course = courseOpt.get();
        List<Lesson> lessons = getLessonsByCourse(id);
        List<Quiz> quizzes = getQuizzesByCourse(id);
        if (lessons == null) lessons = Collections.emptyList();
        if (quizzes == null) quizzes = Collections.emptyList();

        boolean isAuthenticated = isAuthenticatedUser(auth);
        List<Progress> userProgresses = getUserProgresses(auth, isAuthenticated);

        List<Long> completedLessonIds = new ArrayList<>();
        List<Long> completedQuizIds = new ArrayList<>();
        boolean enrolled = false;

        for (Progress p : userProgresses) {
            Lesson l = p.getLesson();
            Quiz q = p.getQuiz();

            if (l != null && l.getCourse() != null && id.equals(l.getCourse().getId())) {
                enrolled = true;
                if (Boolean.TRUE.equals(p.getCompleted()) && !completedLessonIds.contains(l.getId())) {
                    completedLessonIds.add(l.getId());
                }
            }

            if (q != null && q.getCourse() != null && id.equals(q.getCourse().getId())) {
                enrolled = true;
                if (Boolean.TRUE.equals(p.getCompleted()) && !completedQuizIds.contains(q.getId())) {
                    completedQuizIds.add(q.getId());
                }
            }
        }

        int totalItems = lessons.size() + quizzes.size();
        int completedCount = completedLessonIds.size() + completedQuizIds.size();
        int progressPercent = totalItems == 0 ? 0 : (int) Math.round((completedCount * 100.0) / totalItems);
        boolean completedCourse = totalItems > 0 && completedCount >= totalItems;

        Lesson selectedLesson = lessons.isEmpty() ? null : lessons.get(0);

        data.put("course", course);
        data.put("courseId", id);
        data.put("lessons", lessons);
        data.put("quizzes", quizzes);
        data.put("totalLessons", lessons.size());
        data.put("selectedLesson", selectedLesson);
        data.put("completedLessonIds", completedLessonIds);
        data.put("completedQuizIds", completedQuizIds);
        data.put("progressPercent", progressPercent);
        data.put("enrolled", enrolled);
        data.put("completedCourse", completedCourse);
        data.put("isAuthenticated", isAuthenticated);
        return data;
    }

    @Override
    public Map<String, Object> getLessonViewData(Long courseId, Long lessonId, Authentication auth) {
        Map<String, Object> data = new HashMap<>();
        Optional<Course> courseOpt = findById(courseId);
        if (courseOpt.isEmpty()) return data;

        Course course = courseOpt.get();
        List<Lesson> lessons = getLessonsByCourse(courseId);
        List<Quiz> quizzes = getQuizzesByCourse(courseId);
        if (lessons == null) lessons = Collections.emptyList();
        if (quizzes == null) quizzes = Collections.emptyList();

        Lesson currentLesson = lessonService.findById(lessonId).orElse(null);
        if (currentLesson == null) return data;

        int lessonIndex = -1;
        for (int i = 0; i < lessons.size(); i++) {
            if (lessons.get(i).getId().equals(lessonId)) {
                lessonIndex = i;
                break;
            }
        }

        boolean isAuthenticated = isAuthenticatedUser(auth);
        List<Progress> userProgresses = getUserProgresses(auth, isAuthenticated);
        List<Long> completedLessonIds = extractCompletedLessonIdsForCourse(userProgresses, courseId);
        List<Long> completedQuizIds = extractCompletedQuizIdsForCourse(userProgresses, courseId);

        int totalItems = lessons.size() + quizzes.size();
        int completedCount = completedLessonIds.size() + completedQuizIds.size();
        int progressPercent = totalItems == 0 ? 0 : (int) Math.round((completedCount * 100.0) / totalItems);

        data.put("course", course);
        data.put("lesson", currentLesson);
        data.put("lessons", lessons);
        data.put("quizzes", quizzes);
        data.put("lessonIndex", lessonIndex);
        data.put("completedLessonIds", completedLessonIds);
        data.put("completedQuizIds", completedQuizIds);
        data.put("progressPercent", progressPercent);
        return data;
    }

    @Override
    public Map<String, Object> getQuizViewData(Long courseId, Long quizId, Authentication auth) {
        Map<String, Object> data = new HashMap<>();
        Optional<Course> courseOpt = findById(courseId);
        if (courseOpt.isEmpty()) return data;

        Course course = courseOpt.get();
        List<Lesson> lessons = getLessonsByCourse(courseId);
        List<Quiz> quizzes = getQuizzesByCourse(courseId);
        if (lessons == null) lessons = Collections.emptyList();
        if (quizzes == null) quizzes = Collections.emptyList();

        Quiz currentQuiz = quizService.findById(quizId).orElse(null);
        if (currentQuiz == null) return data;

        boolean isAuthenticated = isAuthenticatedUser(auth);
        List<Progress> userProgresses = getUserProgresses(auth, isAuthenticated);
        List<Long> completedLessonIds = extractCompletedLessonIdsForCourse(userProgresses, courseId);
        List<Long> completedQuizIds = extractCompletedQuizIdsForCourse(userProgresses, courseId);

        int totalItems = lessons.size() + quizzes.size();
        int completedCount = completedLessonIds.size() + completedQuizIds.size();
        int progressPercent = totalItems == 0 ? 0 : (int) Math.round((completedCount * 100.0) / totalItems);

        data.put("course", course);
        data.put("quiz", currentQuiz);
        data.put("lessons", lessons);
        data.put("quizzes", quizzes);
        data.put("completedLessonIds", completedLessonIds);
        data.put("completedQuizIds", completedQuizIds);
        data.put("progressPercent", progressPercent);
        return data;
    }

    private boolean isAuthenticatedUser(Authentication auth) {
        return auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName());
    }

    private List<Progress> getUserProgresses(Authentication auth, boolean isAuthenticated) {
        if (!isAuthenticated) return Collections.emptyList();
        String email = securityUtils.getEmailFromAuth(auth);
        List<Progress> progresses = userService.findByEmail(email)
                .map(User::getId)
                .map(userService::getProgressByUser)
                .orElse(Collections.emptyList());
        return progresses != null ? progresses : Collections.emptyList();
    }

    private List<Long> extractCompletedLessonIdsForCourse(List<Progress> progresses, Long courseId) {
        return progresses.stream()
                .filter(p -> p.getLesson() != null
                        && p.getLesson().getCourse() != null
                        && courseId.equals(p.getLesson().getCourse().getId())
                        && Boolean.TRUE.equals(p.getCompleted())
                        && p.getLesson().getId() != null)
                .map(p -> p.getLesson().getId())
                .distinct()
                .collect(Collectors.toList());
    }

    private List<Long> extractCompletedQuizIdsForCourse(List<Progress> progresses, Long courseId) {
        return progresses.stream()
                .filter(p -> p.getQuiz() != null
                        && p.getQuiz().getCourse() != null
                        && courseId.equals(p.getQuiz().getCourse().getId())
                        && Boolean.TRUE.equals(p.getCompleted())
                        && p.getQuiz().getId() != null)
                .map(p -> p.getQuiz().getId())
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Quiz> findQuizById(Long id) {
        return quizService.findById(id);
    }

    @Override
    public Course save(CourseRequest request, Authentication auth) {
        User author = securityUtils.getAuthenticatedUser(auth);
        Course course = new Course();
        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setImageUrl(request.getImageUrl());
        course.setPrice(request.getPrice());
        course.setAuthor(author);
        return courseRepository.save(course);
    }

    @Override
    public Course update(Long id, CourseRequest request) {
        return courseRepository.findById(id).map(course -> {
            course.setTitle(request.getTitle());
            course.setDescription(request.getDescription());
            course.setImageUrl(request.getImageUrl());
            course.setPrice(request.getPrice());
            return courseRepository.save(course);
        }).orElse(null);
    }

    @Override
    public boolean delete(Long id) {
        return courseRepository.findById(id).map(course -> {
            List<Lesson> lessons = course.getLessons();
            List<Quiz> quizzes = course.getQuizzes();
            if (lessons != null) {
                for (Lesson lesson : lessons) {
                    progressRepository.deleteByLessonId(lesson.getId());
                }
            }
            if (quizzes != null) {
                for (Quiz quiz : quizzes) {
                    progressRepository.deleteByQuizId(quiz.getId());
                }
            }
            courseRepository.delete(course);
            return true;
        }).orElse(false);
    }

    @Override
    public boolean isOwner(Long courseId, Authentication auth) {
        User user = securityUtils.getAuthenticatedUser(auth);
        return courseRepository.findById(courseId)
                .map(course -> course.getAuthor() != null && course.getAuthor().getId().equals(user.getId()))
                .orElse(false);
    }

    @Override
    public boolean isOwnerOfLesson(Long lessonId, Authentication auth) {
        User user = securityUtils.getAuthenticatedUser(auth);
        return lessonService.findById(lessonId)
                .map(lesson -> lesson.getCourse() != null
                        && lesson.getCourse().getAuthor() != null
                        && lesson.getCourse().getAuthor().getId().equals(user.getId()))
                .orElse(false);
    }

    @Override
    public boolean isOwnerOfQuiz(Long quizId, Authentication auth) {
        User user = securityUtils.getAuthenticatedUser(auth);
        return quizService.findById(quizId)
                .map(quiz -> quiz.getCourse() != null
                        && quiz.getCourse().getAuthor() != null
                        && quiz.getCourse().getAuthor().getId().equals(user.getId()))
                .orElse(false);
    }
}
