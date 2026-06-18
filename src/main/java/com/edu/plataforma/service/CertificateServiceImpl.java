package com.edu.plataforma.service;

import com.edu.plataforma.event.CourseCompletionEvent;
import com.edu.plataforma.model.*;
import com.edu.plataforma.repository.CertificateRepository;
import com.edu.plataforma.repository.ProgressRepository;
import com.edu.plataforma.util.SecurityUtils;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import org.springframework.context.event.EventListener;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

/**
 * Implementation of {@link CertificateService} for certificate management operations.
 */
@Service
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certificateRepository;
    private final UserService userService;
    private final CourseService courseService;
    private final ProgressRepository progressRepository;
    private final SecurityUtils securityUtils;

    public CertificateServiceImpl(CertificateRepository certificateRepository, UserService userService,
                                  CourseService courseService, ProgressRepository progressRepository,
                                  SecurityUtils securityUtils) {
        this.certificateRepository = certificateRepository;
        this.userService = userService;
        this.courseService = courseService;
        this.progressRepository = progressRepository;
        this.securityUtils = securityUtils;
    }

    @Override
    public List<Certificate> findAll() {
        return certificateRepository.findAll();
    }

    @Override
    public Optional<Certificate> findById(Long id) {
        return certificateRepository.findById(id);
    }

    @Override
    public Optional<Certificate> findByUserIdAndCourseId(Long userId, Long courseId) {
        return certificateRepository.findByUserIdAndCourseId(userId, courseId);
    }

    @Override
    public List<Certificate> getUserCertificates(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return Collections.emptyList();
        }
        String email = securityUtils.getEmailFromAuth(auth);
        User user = userService.findByEmail(email).orElse(null);
        if (user == null) return Collections.emptyList();
        List<Certificate> certificates = certificateRepository.findByUserId(user.getId());
        return certificates != null ? certificates : Collections.emptyList();
    }

    @Override
    public Certificate generateCertificate(User user, Course course, Double finalGrade) {
        // Check if certificate already exists for this user+course
        Optional<Certificate> existing = certificateRepository.findByUserIdAndCourseId(user.getId(), course.getId());
        if (existing.isPresent()) {
            return existing.get();
        }

        Certificate certificate = new Certificate();
        certificate.setUser(user);
        certificate.setCourse(course);
        certificate.setIssuedAt(LocalDateTime.now());
        certificate.setCertificateCode(UUID.randomUUID().toString());
        certificate.setFinalGrade(finalGrade != null ? finalGrade : 100.0);

        return certificateRepository.save(certificate);
    }

    @Override
    public Certificate issueCertificate(User user, Long courseId) {
        Course course = courseService.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Curso no encontrado con ID: " + courseId));

        // Validate all lessons and quizzes are completed
        List<Lesson> lessons = courseService.getLessonsByCourse(courseId);
        List<Quiz> quizzes = courseService.getQuizzesByCourse(courseId);
        if (lessons == null) lessons = Collections.emptyList();
        if (quizzes == null) quizzes = Collections.emptyList();

        int totalItems = lessons.size() + quizzes.size();
        int completedCount = countCompletedItemsForUserAndCourse(user.getId(), lessons, quizzes);

        if (totalItems == 0 || completedCount < totalItems) {
            throw new IllegalStateException("No has completado todos los elementos del curso. Completados: "
                    + completedCount + " de " + totalItems);
        }

        // Calculate final grade as percentage of completed items
        double finalGrade = totalItems > 0 ? (completedCount * 100.0 / totalItems) : 100.0;

        return generateCertificate(user, course, finalGrade);
    }

    /**
     * Counts completed items for a user using the given lesson and quiz lists,
     * using an optimized bulk query to avoid N+1.
     */
    private int countCompletedItemsForUserAndCourse(Long userId, List<Lesson> lessons, List<Quiz> quizzes) {
        List<Long> lessonIds = lessons.stream().map(Lesson::getId).toList();
        List<Long> quizIds = quizzes.stream().map(Quiz::getId).toList();

        if (lessonIds.isEmpty() && quizIds.isEmpty()) return 0;

        List<Progress> completed = progressRepository.findByUserIdAndItemIds(
                userId, lessonIds, quizIds);

        return (int) completed.stream()
                .filter(p -> Boolean.TRUE.equals(p.getCompleted()))
                .count();
    }

    @Override
    @EventListener
    public void handleCourseCompletion(CourseCompletionEvent event) {
        User user = event.getUser();
        Course course = event.getCourse();

        // Verify if certificate already exists
        Optional<Certificate> existing = certificateRepository.findByUserIdAndCourseId(user.getId(), course.getId());
        if (existing.isEmpty()) {
            generateCertificate(user, course, 100.0);
        }
    }

    @Override
    public byte[] generatePdfCertificate(Certificate certificate) {
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, baos);
            document.open();

            // --- Page border ---
            Rectangle pageRect = new Rectangle(36, 36, PageSize.A4.getWidth() - 36, PageSize.A4.getHeight() - 36);
            pageRect.setBorder(Rectangle.BOX);
            pageRect.setBorderWidth(2);
            pageRect.setBorderColor(Color.DARK_GRAY);
            document.add(pageRect);

            // --- Decorative inner border ---
            Rectangle innerRect = new Rectangle(50, 50, PageSize.A4.getWidth() - 50, PageSize.A4.getHeight() - 50);
            innerRect.setBorder(Rectangle.BOX);
            innerRect.setBorderWidth(0.5f);
            innerRect.setBorderColor(Color.LIGHT_GRAY);
            document.add(innerRect);

            // --- Spacing ---
            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));

            // --- Title ---
            Paragraph title = new Paragraph("CERTIFICADO", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 32));
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // --- Decorative line ---
            Paragraph line = new Paragraph("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            line.setAlignment(Element.ALIGN_CENTER);
            line.setSpacingAfter(20);
            document.add(line);

            // --- Subtitle ---
            Paragraph subtitle = new Paragraph("Otorgado a:", FontFactory.getFont(FontFactory.HELVETICA, 16));
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(10);
            document.add(subtitle);

            // --- User name ---
            Font nameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24);
            nameFont.setColor(new Color(0, 102, 204));
            Paragraph userName = new Paragraph(certificate.getUser().getName(), nameFont);
            userName.setAlignment(Element.ALIGN_CENTER);
            userName.setSpacingAfter(20);
            document.add(userName);

            // --- Course completion text ---
            Paragraph completedText = new Paragraph("Por haber completado el curso:",
                    FontFactory.getFont(FontFactory.HELVETICA, 14));
            completedText.setAlignment(Element.ALIGN_CENTER);
            completedText.setSpacingAfter(10);
            document.add(completedText);

            // --- Course title ---
            Font courseFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            courseFont.setColor(new Color(51, 102, 51));
            Paragraph courseName = new Paragraph(certificate.getCourse().getTitle(), courseFont);
            courseName.setAlignment(Element.ALIGN_CENTER);
            courseName.setSpacingAfter(30);
            document.add(courseName);

            // --- Separator ---
            Paragraph sep = new Paragraph("────────────────────────────────────");
            sep.setAlignment(Element.ALIGN_CENTER);
            sep.setSpacingAfter(20);
            document.add(sep);

            // --- Grade (if available) ---
            if (certificate.getFinalGrade() != null) {
                Paragraph grade = new Paragraph("Calificación final: " + String.format("%.1f%%", certificate.getFinalGrade()),
                        FontFactory.getFont(FontFactory.HELVETICA, 14));
                grade.setAlignment(Element.ALIGN_CENTER);
                grade.setSpacingAfter(15);
                document.add(grade);
            }

            // --- Date ---
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy", new Locale("es", "ES"));
            Paragraph date = new Paragraph("Fecha de emisión: " + certificate.getIssuedAt().format(formatter),
                    FontFactory.getFont(FontFactory.HELVETICA, 12));
            date.setAlignment(Element.ALIGN_CENTER);
            date.setSpacingAfter(30);
            document.add(date);

            // --- Certificate code ---
            Paragraph codeLabel = new Paragraph("Código de certificado:",
                    FontFactory.getFont(FontFactory.HELVETICA, 10));
            codeLabel.setAlignment(Element.ALIGN_CENTER);
            codeLabel.setSpacingAfter(4);
            document.add(codeLabel);

            Font codeFont = FontFactory.getFont(FontFactory.COURIER, 9);
            codeFont.setColor(Color.GRAY);
            Paragraph code = new Paragraph(certificate.getCertificateCode(), codeFont);
            code.setAlignment(Element.ALIGN_CENTER);
            document.add(code);

        } catch (Exception e) {
            throw new RuntimeException("Error al generar el PDF del certificado", e);
        } finally {
            document.close();
        }

        return baos.toByteArray();
    }

    @Override
    public Certificate save(Certificate certificate) {
        return certificateRepository.save(certificate);
    }

    @Override
    public Certificate update(Long id, Certificate certificateDetails) {
        return certificateRepository.findById(id).map(certificate -> {
            certificate.setUser(certificateDetails.getUser());
            certificate.setCourse(certificateDetails.getCourse());
            certificate.setIssuedAt(certificateDetails.getIssuedAt());
            certificate.setCertificateCode(certificateDetails.getCertificateCode());
            certificate.setFinalGrade(certificateDetails.getFinalGrade());
            return certificateRepository.save(certificate);
        }).orElse(null);
    }

    @Override
    public boolean delete(Long id) {
        if (certificateRepository.existsById(id)) {
            certificateRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
