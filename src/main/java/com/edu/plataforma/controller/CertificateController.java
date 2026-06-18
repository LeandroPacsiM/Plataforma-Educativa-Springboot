package com.edu.plataforma.controller;

import com.edu.plataforma.model.Certificate;
import com.edu.plataforma.model.User;
import com.edu.plataforma.service.CertificateService;
import com.edu.plataforma.util.SecurityUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/certificates")
public class CertificateController {

    private final CertificateService certificateService;
    private final SecurityUtils securityUtils;

    public CertificateController(CertificateService certificateService, SecurityUtils securityUtils) {
        this.certificateService = certificateService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    public List<Certificate> getAllCertificates() {
        return certificateService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Certificate> getCertificateById(@PathVariable Long id) {
        return certificateService.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Certificate createCertificate(@RequestBody Certificate certificate) {
        return certificateService.save(certificate);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Certificate> updateCertificate(@PathVariable Long id, @RequestBody Certificate certificateDetails) {
        Certificate updatedCertificate = certificateService.update(id, certificateDetails);
        return updatedCertificate != null ? ResponseEntity.ok(updatedCertificate) : ResponseEntity.notFound().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCertificate(@PathVariable Long id) {
        return certificateService.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadCertificate(@PathVariable Long id, Authentication auth) {
        // Get the certificate
        Certificate certificate = certificateService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Certificado no encontrado con ID: " + id));

        // Get authenticated user
        User user = securityUtils.getAuthenticatedUser(auth);

        // Verify the certificate belongs to this user or the user is admin
        boolean isOwner = certificate.getUser().getId().equals(user.getId());
        boolean isAdmin = user.getRole() == com.edu.plataforma.model.Role.ADMIN;

        if (!isOwner && !isAdmin) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN).build();
        }

        // Generate fresh PDF
        byte[] pdfBytes = certificateService.generatePdfCertificate(certificate);

        // Build filename from course name
        String courseName = certificate.getCourse().getTitle()
                .replaceAll("[^a-zA-Z0-9\\s]", "")
                .replaceAll("\\s+", "-")
                .toLowerCase();
        String filename = "certificate-" + courseName + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdfBytes.length)
                .body(pdfBytes);
    }

    /**
     * Issues a certificate for the authenticated user for a given course.
     * All lessons and quizzes must be completed.
     */
    @GetMapping("/issue")
    public ResponseEntity<Certificate> issueCertificate(Authentication auth, @RequestParam Long courseId) {
        User user = securityUtils.getAuthenticatedUser(auth);
        Certificate certificate = certificateService.issueCertificate(user, courseId);
        return ResponseEntity.ok(certificate);
    }

}