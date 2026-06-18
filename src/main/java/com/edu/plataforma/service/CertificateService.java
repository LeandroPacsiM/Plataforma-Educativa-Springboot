package com.edu.plataforma.service;

import com.edu.plataforma.event.CourseCompletionEvent;
import com.edu.plataforma.model.Certificate;
import com.edu.plataforma.model.Course;
import com.edu.plataforma.model.User;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for certificate management operations.
 */
public interface CertificateService {

    List<Certificate> findAll();

    Optional<Certificate> findById(Long id);

    Optional<Certificate> findByUserIdAndCourseId(Long userId, Long courseId);

    List<Certificate> getUserCertificates(Authentication auth);

    Certificate generateCertificate(User user, Course course, Double finalGrade);

    Certificate issueCertificate(User user, Long courseId);

    void handleCourseCompletion(CourseCompletionEvent event);

    byte[] generatePdfCertificate(Certificate certificate);

    Certificate save(Certificate certificate);

    Certificate update(Long id, Certificate certificateDetails);

    boolean delete(Long id);
}
