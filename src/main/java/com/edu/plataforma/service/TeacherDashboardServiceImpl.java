package com.edu.plataforma.service;

import com.edu.plataforma.model.*;
import com.edu.plataforma.repository.CertificateRepository;
import com.edu.plataforma.repository.CourseRepository;
import com.edu.plataforma.repository.EnrollmentRepository;
import com.edu.plataforma.repository.ProgressRepository;
import com.edu.plataforma.util.SecurityUtils;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TeacherDashboardServiceImpl implements TeacherDashboardService {

    private final UserService userService;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CertificateRepository certificateRepository;
    private final ProgressRepository progressRepository;
    private final SecurityUtils securityUtils;

    public TeacherDashboardServiceImpl(UserService userService,
                                       CourseRepository courseRepository,
                                       EnrollmentRepository enrollmentRepository,
                                       CertificateRepository certificateRepository,
                                       ProgressRepository progressRepository,
                                       SecurityUtils securityUtils) {
        this.userService = userService;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.certificateRepository = certificateRepository;
        this.progressRepository = progressRepository;
        this.securityUtils = securityUtils;
    }

    @Override
    public Map<String, Object> getDashboardData(Authentication auth) {
        Map<String, Object> data = new HashMap<>();

        String email = securityUtils.getEmailFromAuth(auth);
        User teacher = userService.findByEmail(email).orElse(null);
        if (teacher == null) {
            data.put("stats", Collections.emptyMap());
            data.put("recentActivity", Collections.emptyList());
            data.put("topCourses", Collections.emptyList());
            return data;
        }

        // Get teacher's courses
        List<Course> myCourses = courseRepository.findByAuthorId(teacher.getId());
        if (myCourses == null) myCourses = Collections.emptyList();
        List<Long> courseIds = myCourses.stream().map(Course::getId).collect(Collectors.toList());

        // Stats
        long totalCourses = myCourses.size();
        long totalStudents = 0;
        long totalCertificates = 0;
        long newEnrollments = 0;
        long newCertificates = 0;
        long totalLessons = 0;
        long totalQuizzes = 0;

        if (!courseIds.isEmpty()) {
            totalStudents = enrollmentRepository.countByCourse_IdIn(courseIds);
            totalCertificates = certificateRepository.countByCourse_IdIn(courseIds);

            LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);

            // Count recent enrollments and certificates
            List<Enrollment> allEnrollments = enrollmentRepository.findByCourse_IdIn(courseIds);
            if (allEnrollments != null) {
                for (Enrollment e : allEnrollments) {
                    if (e.getEnrolledAt() != null && e.getEnrolledAt().isAfter(thirtyDaysAgo)) {
                        newEnrollments++;
                    }
                }
            }

            List<Certificate> allCerts = certificateRepository.findByCourse_IdIn(courseIds);
            if (allCerts != null) {
                for (Certificate c : allCerts) {
                    if (c.getIssuedAt() != null && c.getIssuedAt().isAfter(thirtyDaysAgo)) {
                        newCertificates++;
                    }
                }
            }

            // Count total lessons and quizzes
            for (Course c : myCourses) {
                totalLessons += (c.getLessons() != null ? c.getLessons().size() : 0);
                totalQuizzes += (c.getQuizzes() != null ? c.getQuizzes().size() : 0);
            }
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCourses", totalCourses);
        stats.put("totalStudents", totalStudents);
        stats.put("totalCertificates", totalCertificates);
        stats.put("newEnrollments", newEnrollments);
        stats.put("newCertificates", newCertificates);
        stats.put("totalLessons", totalLessons);
        stats.put("totalQuizzes", totalQuizzes);
        data.put("stats", stats);

        // Recent activity (enrollments + certificates)
        List<Map<String, Object>> activity = new ArrayList<>();

        if (!courseIds.isEmpty()) {
            List<Enrollment> recentEnrollments = enrollmentRepository.findByCourse_IdIn(courseIds);
            if (recentEnrollments != null) {
                for (Enrollment e : recentEnrollments) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("action", "Nueva inscripción");
                    item.put("course", e.getCourse().getTitle());
                    item.put("user", e.getUser().getName());
                    item.put("time", e.getEnrolledAt() != null ? timeAgo(e.getEnrolledAt()) : "");
                    item.put("type", "enrollment");
                    activity.add(item);
                }
            }

            List<Certificate> recentCerts = certificateRepository.findByCourse_IdIn(courseIds);
            if (recentCerts != null) {
                for (Certificate c : recentCerts) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("action", "Certificado obtenido");
                    item.put("course", c.getCourse().getTitle());
                    item.put("user", c.getUser().getName());
                    item.put("time", c.getIssuedAt() != null ? timeAgo(c.getIssuedAt()) : "");
                    item.put("type", "certificate");
                    activity.add(item);
                }
            }
        }

        // Sort by most recent first (approximate by putting enrollments first)
        // In a real app you'd sort by timestamp
        data.put("recentActivity", activity.stream().limit(10).collect(Collectors.toList()));

        // Top courses by enrollment count
        List<Map<String, Object>> topCourses = new ArrayList<>();
        for (Course course : myCourses) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", course.getId());
            item.put("title", course.getTitle());
            item.put("imageUrl", course.getImageUrl());
            item.put("price", course.getPrice());
            item.put("lessonCount", course.getLessons() != null ? course.getLessons().size() : 0);
            item.put("quizCount", course.getQuizzes() != null ? course.getQuizzes().size() : 0);

            // Count students enrolled in this course
            List<Enrollment> courseEnrollments = enrollmentRepository.findByCourse_IdIn(List.of(course.getId()));
            item.put("studentCount", courseEnrollments != null ? courseEnrollments.size() : 0);

            topCourses.add(item);
        }

        // Sort by studentCount descending
        topCourses.sort((a, b) -> Long.compare(
            ((Number) b.get("studentCount")).longValue(),
            ((Number) a.get("studentCount")).longValue()
        ));

        data.put("topCourses", topCourses);
        return data;
    }

    @Override
    public Map<String, Object> getCoursesData(Authentication auth) {
        Map<String, Object> data = new HashMap<>();

        String email = securityUtils.getEmailFromAuth(auth);
        User teacher = userService.findByEmail(email).orElse(null);
        if (teacher == null) {
            data.put("courses", Collections.emptyList());
            data.put("stats", Collections.emptyMap());
            return data;
        }

        List<Course> myCourses = courseRepository.findByAuthorId(teacher.getId());
        if (myCourses == null) myCourses = Collections.emptyList();

        long totalStudents = 0;
        long publishedCount = 0;
        List<Map<String, Object>> coursesList = new ArrayList<>();

        for (Course course : myCourses) {
            // Lesson and quiz counts
            int lessonCount = course.getLessons() != null ? course.getLessons().size() : 0;
            int quizCount = course.getQuizzes() != null ? course.getQuizzes().size() : 0;

            // Student count
            List<Enrollment> enrollments = enrollmentRepository.findByCourse_IdIn(List.of(course.getId()));
            long studentCount = enrollments != null ? enrollments.size() : 0;
            totalStudents += studentCount;

            // Completion rate
            double completionRate = 0;
            int totalItems = lessonCount + quizCount;
            if (totalItems > 0 && studentCount > 0) {
                List<Progress> progresses = progressRepository.findByLesson_CourseIdOrQuiz_CourseId(course.getId(), course.getId());
                if (progresses != null && !progresses.isEmpty()) {
                    long completedCount = progresses.stream()
                            .filter(p -> Boolean.TRUE.equals(p.getCompleted()))
                            .count();
                    long totalProgressEntries = progresses.size();
                    completionRate = Math.round((completedCount * 100.0 / totalProgressEntries) * 10.0) / 10.0;
                }
            }

            // Category (inferred from title for now)
            String category = inferCategory(course.getTitle());

            publishedCount++;

            Map<String, Object> item = new HashMap<>();
            item.put("id", course.getId());
            item.put("title", course.getTitle());
            item.put("description", course.getDescription());
            item.put("imageUrl", course.getImageUrl() != null ? course.getImageUrl() : "");
            item.put("price", course.getPrice() != null ? course.getPrice() : 0);
            item.put("lessonCount", lessonCount);
            item.put("quizCount", quizCount);
            item.put("studentCount", studentCount);
            item.put("completionRate", completionRate);
            item.put("category", category);
            item.put("status", "published");
            coursesList.add(item);
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStudents", totalStudents);
        stats.put("publishedCount", publishedCount);
        data.put("stats", stats);
        data.put("courses", coursesList);
        return data;
    }

    private String inferCategory(String title) {
        String t = title.toLowerCase();
        if (t.contains("java") || t.contains("spring") || t.contains("sql") || t.contains("docker")) return "Backend";
        if (t.contains("typescript") || t.contains("react") || t.contains("angular") || t.contains("html") || t.contains("css")) return "Frontend";
        if (t.contains("python") || t.contains("data") || t.contains("machine") || t.contains("ai")) return "Data";
        if (t.contains("seguridad") || t.contains("security") || t.contains("ciberseguridad")) return "Seguridad";
        return "General";
    }

    private String timeAgo(LocalDateTime dateTime) {
        LocalDateTime now = LocalDateTime.now();
        long minutes = java.time.Duration.between(dateTime, now).toMinutes();
        if (minutes < 1) return "ahora";
        if (minutes < 60) return "hace " + minutes + " min";
        long hours = minutes / 60;
        if (hours < 24) return "hace " + hours + "h";
        long days = hours / 24;
        if (days < 30) return "hace " + days + "d";
        return "hace " + (days / 30) + " meses";
    }
}
