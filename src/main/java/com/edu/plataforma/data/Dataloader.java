package com.edu.plataforma.data;

import com.edu.plataforma.repository.*;
import com.edu.plataforma.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;

@Configuration
@RequiredArgsConstructor
public class Dataloader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final QuizRepository quizRepository;
    private final ProgressRepository progressRepository;
    private final CertificateRepository certificateRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            loadUserData();
        }
        if (courseRepository.count() == 0) {
            loadCourseData();
        }
    }

    private void loadUserData() {
        User admin = new User();
        admin.setEmail("admin@plataforma.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setName("Administrador");
        admin.setRole(Role.ADMIN);

        User student = new User();
        student.setEmail("user@emai.com");
        student.setPassword(passwordEncoder.encode("user123"));
        student.setName("user");
        student.setRole(Role.USER);

        User teacher = new User();
        teacher.setEmail("teacher@plataforma.com");
        teacher.setPassword(passwordEncoder.encode("teacher123"));
        teacher.setName("Profesor Demo");
        teacher.setRole(Role.TEACHER);

        userRepository.saveAll(Arrays.asList(admin, student, teacher));
        System.out.println("Usuarios cargados exitosamente.");
    }

    private void loadCourseData() {
        User student = userRepository.findByEmail("user@emai.com").orElseThrow();
        User teacher = userRepository.findByEmail("teacher@plataforma.com").orElseThrow();

        // Curso 1: Java
        Course javaCourse = new Course();
        javaCourse.setTitle("Fundamentos de Java");
        javaCourse.setDescription("Un curso completo para aprender las bases de Java desde cero.");
        javaCourse.setImageUrl("https://img.icons8.com/color/144/java-coffee-cup-logo.png");
        javaCourse.setPrice(49.99);
        javaCourse.setAuthor(teacher);
        courseRepository.save(javaCourse);

        Lesson lesson1 = new Lesson();
        lesson1.setTitle("Introducción a Java");
        lesson1.setContent("Java es un lenguaje orientado a objetos...");
        lesson1.setType("TEXT");
        lesson1.setCourse(javaCourse);

        Lesson lesson2 = new Lesson();
        lesson2.setTitle("Variables y Tipos de Datos");
        lesson2.setContent("https://www.youtube.com/embed/dQw4w9WgXcQ");
        lesson2.setType("VIDEO");
        lesson2.setCourse(javaCourse);

        lessonRepository.saveAll(Arrays.asList(lesson1, lesson2));

        Quiz quiz1 = new Quiz();
        quiz1.setQuestion("¿Qué es Java?");
        quiz1.setOptionA("Un lenguaje de programación");
        quiz1.setOptionB("Un tipo de café");
        quiz1.setOptionC("Un sistema operativo");
        quiz1.setCorrectAnswer("A");
        quiz1.setCourse(javaCourse);

        quizRepository.save(quiz1);

        // Curso 2: Spring Boot
        Course springCourse = new Course();
        springCourse.setTitle("Spring Boot Masterclass");
        springCourse.setDescription("Domina el desarrollo de microservicios con Spring Boot.");
        springCourse.setImageUrl("https://img.icons8.com/color/144/spring-logo.png");
        springCourse.setPrice(59.99);
        springCourse.setAuthor(teacher);
        courseRepository.save(springCourse);

        Lesson sLesson1 = new Lesson();
        sLesson1.setTitle("Qué es Spring Boot");
        sLesson1.setContent("Spring Boot facilita la creación de aplicaciones...");
        sLesson1.setType("TEXT");
        sLesson1.setCourse(springCourse);

        lessonRepository.save(sLesson1);

        Quiz sQuiz1 = new Quiz();
        sQuiz1.setQuestion("¿Cuál es la ventaja principal de Spring Boot?");
        sQuiz1.setOptionA("Configuración automática");
        sQuiz1.setOptionB("Es más lento que Spring MVC");
        sQuiz1.setOptionC("Solo sirve para frontend");
        sQuiz1.setCorrectAnswer("A");
        sQuiz1.setCourse(springCourse);

        quizRepository.save(sQuiz1);

        // Curso 3: TypeScript (nuevo, sin comprar)
        Course tsCourse = new Course();
        tsCourse.setTitle("TypeScript desde Cero");
        tsCourse.setDescription("Aprende TypeScript desde lo básico hasta patrones avanzados.");
        tsCourse.setImageUrl("https://img.icons8.com/color/144/typescript.png");
        tsCourse.setPrice(39.99);
        tsCourse.setAuthor(teacher);
        courseRepository.save(tsCourse);

        Lesson tsLesson1 = new Lesson();
        tsLesson1.setTitle("Introducción a TypeScript");
        tsLesson1.setContent("TypeScript es un superconjunto de JavaScript que añade tipado estático...");
        tsLesson1.setType("TEXT");
        tsLesson1.setCourse(tsCourse);

        Lesson tsLesson2 = new Lesson();
        tsLesson2.setTitle("Tipos y Interfaces");
        tsLesson2.setContent("https://www.youtube.com/embed/dQw4w9WgXcQ");
        tsLesson2.setType("VIDEO");
        tsLesson2.setCourse(tsCourse);

        lessonRepository.saveAll(Arrays.asList(tsLesson1, tsLesson2));

        Quiz tsQuiz1 = new Quiz();
        tsQuiz1.setQuestion("¿Qué ventaja principal ofrece TypeScript sobre JavaScript?");
        tsQuiz1.setOptionA("Tipado estático");
        tsQuiz1.setOptionB("Es más rápido en el navegador");
        tsQuiz1.setOptionC("No necesita compilación");
        tsQuiz1.setCorrectAnswer("A");
        tsQuiz1.setCourse(tsCourse);

        quizRepository.save(tsQuiz1);

        // Progreso mock para user: ha completado la lección 1 de Java
        Progress prog1 = new Progress();
        prog1.setUser(student);
        prog1.setLesson(lesson1);
        prog1.setCompleted(true);
        prog1.setCompletionDate(LocalDateTime.now().minusDays(2));

        progressRepository.save(prog1);

        // Seed certificate: student has completed Java course
        // Create progress for remaining Java items (lesson2 + quiz1) to meet completion requirement
        Progress progLesson2 = new Progress();
        progLesson2.setUser(student);
        progLesson2.setLesson(lesson2);
        progLesson2.setCompleted(true);
        progLesson2.setCompletionDate(LocalDateTime.now().minusDays(1));

        Progress progQuiz1 = new Progress();
        progQuiz1.setUser(student);
        progQuiz1.setQuiz(quiz1);
        progQuiz1.setCompleted(true);
        progQuiz1.setCompletionDate(LocalDateTime.now().minusDays(1));

        progressRepository.saveAll(Arrays.asList(progLesson2, progQuiz1));

        Certificate certJava = new Certificate();
        certJava.setUser(student);
        certJava.setCourse(javaCourse);
        certJava.setIssuedAt(LocalDateTime.now().minusDays(1));
        certJava.setCertificateCode(UUID.randomUUID().toString());
        certJava.setFinalGrade(95.0);

        certificateRepository.save(certJava);

        System.out.println("Cursos, lecciones, quizzes, progreso y certificados cargados exitosamente.");
    }
}
