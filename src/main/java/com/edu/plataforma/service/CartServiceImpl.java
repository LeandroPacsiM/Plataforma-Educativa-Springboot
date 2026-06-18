package com.edu.plataforma.service;

import com.edu.plataforma.dto.CartItemDTO;
import com.edu.plataforma.model.*;
import com.edu.plataforma.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Implementation of {@link CartService} for checkout operations.
 * Creates enrollments (not progress records) when a user purchases courses.
 */
@Service
public class CartServiceImpl implements CartService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseService courseService;

    public CartServiceImpl(EnrollmentRepository enrollmentRepository, CourseService courseService) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseService = courseService;
    }

    @Override
    public Map<String, Object> checkout(User user, List<CartItemDTO> items) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (items == null || items.isEmpty()) {
            result.put("success", false);
            result.put("message", "El carrito está vacío");
            return result;
        }

        int enrolledCount = 0;
        for (CartItemDTO item : items) {
            Long courseId = item.getCourseId();
            boolean alreadyEnrolled = enrollmentRepository.existsByUserIdAndCourseId(user.getId(), courseId);
            if (alreadyEnrolled) continue;

            Optional<Course> courseOpt = courseService.findById(courseId);
            if (courseOpt.isEmpty()) continue;

            Enrollment enrollment = new Enrollment();
            enrollment.setUser(user);
            enrollment.setCourse(courseOpt.get());
            enrollment.setEnrolledAt(LocalDateTime.now());
            enrollmentRepository.save(enrollment);
            enrolledCount++;
        }

        result.put("success", true);
        result.put("message", enrolledCount > 0
                ? "Compra realizada exitosamente"
                : "Ya estás matriculado en estos cursos");
        result.put("enrolledCount", enrolledCount);
        return result;
    }
}
