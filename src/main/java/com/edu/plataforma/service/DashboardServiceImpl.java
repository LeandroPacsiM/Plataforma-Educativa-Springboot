package com.edu.plataforma.service;

import com.edu.plataforma.model.*;
import com.edu.plataforma.repository.EnrollmentRepository;
import com.edu.plataforma.util.SecurityUtils;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of {@link DashboardService} providing dashboard data.
 * Uses {@link EnrollmentRepository} to determine which courses a user is enrolled in,
 * and {@link Progress} records to calculate completion percentages.
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    private final UserService userService;
    private final CourseService courseService;
    private final SecurityUtils securityUtils;
    private final EnrollmentRepository enrollmentRepository;

    public DashboardServiceImpl(UserService userService, CourseService courseService,
                                SecurityUtils securityUtils, EnrollmentRepository enrollmentRepository) {
        this.userService = userService;
        this.courseService = courseService;
        this.securityUtils = securityUtils;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    public Map<String, Object> getHomeData(Authentication auth) {
        Map<String, Object> data = new HashMap<>();
        boolean isAuthenticated = auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName());
        data.put("isAuthenticated", isAuthenticated);

        List<Course> allCourses = courseService.findAll();
        if (allCourses == null) allCourses = Collections.emptyList();

        if (isAuthenticated) {
            String email = securityUtils.getEmailFromAuth(auth);
            User user = userService.findByEmail(email).orElse(null);
            if (user != null) {
                // Get enrolled courses via EnrollmentRepository
                List<Enrollment> enrollments = enrollmentRepository.findByUserId(user.getId());
                if (enrollments == null) enrollments = Collections.emptyList();

                List<Long> enrolledCourseIds = enrollments.stream()
                        .map(e -> e.getCourse().getId())
                        .collect(Collectors.toList());

                // Get progress for progress calculation
                List<Progress> progresses = userService.getProgressByUser(user.getId());
                if (progresses == null) progresses = Collections.emptyList();

                Map<Long, List<Progress>> progressByCourse = progresses.stream()
                        .filter(p -> (p.getLesson() != null && p.getLesson().getCourse() != null) || (p.getQuiz() != null && p.getQuiz().getCourse() != null))
                        .collect(Collectors.groupingBy(p -> p.getLesson() != null ? p.getLesson().getCourse().getId() : p.getQuiz().getCourse().getId()));

                List<Map<String, Object>> enrolledCourses = new ArrayList<>();
                for (Long cid : enrolledCourseIds) {
                    Optional<Course> co = courseService.findById(cid);
                    if (co.isEmpty()) continue;
                    Course c = co.get();
                    List<Progress> cp = progressByCourse.getOrDefault(cid, Collections.emptyList());
                    long completed = cp.stream().filter(p -> Boolean.TRUE.equals(p.getCompleted())).count();
                    int total = 0;
                    List<Lesson> les = courseService.getLessonsByCourse(cid);
                    if (les != null) total += les.size();
                    List<Quiz> quiz = courseService.getQuizzesByCourse(cid);
                    if (quiz != null) total += quiz.size();
                    int pct = total == 0 ? 0 : (int) Math.round((completed * 100.0) / total);
                    Map<String, Object> item = new HashMap<>();
                    item.put("course", c);
                    item.put("progressPercent", pct);
                    item.put("completed", pct >= 100);
                    enrolledCourses.add(item);
                }
                data.put("enrolledCourses", enrolledCourses);

                List<Course> availableCourses = allCourses.stream()
                        .filter(c -> !enrolledCourseIds.contains(c.getId()))
                        .collect(Collectors.toList());
                data.put("availableCourses", availableCourses);
            } else {
                data.put("enrolledCourses", Collections.emptyList());
                data.put("availableCourses", allCourses);
            }
        } else {
            data.put("enrolledCourses", Collections.emptyList());
            data.put("availableCourses", allCourses);
        }

        return data;
    }
}
