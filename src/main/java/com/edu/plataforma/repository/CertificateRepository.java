package com.edu.plataforma.repository;

import com.edu.plataforma.model.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    List<Certificate> findByUserId(Long userId);
    Optional<Certificate> findByUserIdAndCourseId(Long userId, Long courseId);
    List<Certificate> findByCourse_IdIn(List<Long> courseIds);
    Long countByCourse_IdIn(List<Long> courseIds);
}
