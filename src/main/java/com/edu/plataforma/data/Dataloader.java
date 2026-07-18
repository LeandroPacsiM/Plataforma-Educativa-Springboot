package com.edu.plataforma.data;

import com.edu.plataforma.repository.*;
import com.edu.plataforma.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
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
    private final EnrollmentRepository enrollmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            loadUserData();
        }
        if (courseRepository.count() == 0) {
            loadCourseData();
        }

        // Migration: ensure all existing users are enabled
        List<User> allUsers = userRepository.findAll();
        boolean needsUpdate = false;
        for (User u : allUsers) {
            if (!u.isEnabled()) {
                u.setEnabled(true);
                needsUpdate = true;
            }
        }
        if (needsUpdate) {
            userRepository.saveAll(allUsers);
        }
    }

    private void loadUserData() {
        User admin = new User();
        admin.setEmail("admin@plataforma.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setName("Administrador");
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);

        User student = new User();
        student.setEmail("user@emai.com");
        student.setPassword(passwordEncoder.encode("user123"));
        student.setName("user");
        student.setRole(Role.USER);
        student.setEnabled(true);

        User teacher = new User();
        teacher.setEmail("teacher@plataforma.com");
        teacher.setPassword(passwordEncoder.encode("teacher123"));
        teacher.setName("Profesor Demo");
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);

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

        // Curso 4: Python para Data Science
        Course pythonCourse = new Course();
        pythonCourse.setTitle("Python para Data Science");
        pythonCourse.setDescription("Domina Python con librerías como Pandas, NumPy y Matplotlib para análisis de datos y machine learning.");
        pythonCourse.setImageUrl("https://img.icons8.com/color/144/python.png");
        pythonCourse.setPrice(44.99);
        pythonCourse.setAuthor(teacher);
        courseRepository.save(pythonCourse);

        Lesson pyL1 = new Lesson();
        pyL1.setTitle("Introducción a Python y Jupyter");
        pyL1.setContent("Python es el lenguaje más usado en ciencia de datos gracias a su ecosistema de librerías...");
        pyL1.setType("TEXT");
        pyL1.setCourse(pythonCourse);

        Lesson pyL2 = new Lesson();
        pyL2.setTitle("Pandas: manipulación de datos");
        pyL2.setContent("https://www.youtube.com/embed/dQw4w9WgXcQ");
        pyL2.setType("VIDEO");
        pyL2.setCourse(pythonCourse);

        lessonRepository.saveAll(Arrays.asList(pyL1, pyL2));

        Quiz pyQuiz = new Quiz();
        pyQuiz.setQuestion("¿Qué librería de Python se usa para manipulación y análisis de datos?");
        pyQuiz.setOptionA("Pandas");
        pyQuiz.setOptionB("Matplotlib");
        pyQuiz.setOptionC("Flask");
        pyQuiz.setCorrectAnswer("A");
        pyQuiz.setCourse(pythonCourse);

        quizRepository.save(pyQuiz);

        // Curso 5: React y Next.js
        Course reactCourse = new Course();
        reactCourse.setTitle("React y Next.js");
        reactCourse.setDescription("Aprende desarrollo frontend moderno con React 19 y Next.js, desde componentes hasta server actions.");
        reactCourse.setImageUrl("https://img.icons8.com/color/144/react-native.png");
        reactCourse.setPrice(54.99);
        reactCourse.setAuthor(teacher);
        courseRepository.save(reactCourse);

        Lesson rL1 = new Lesson();
        rL1.setTitle("Componentes y JSX");
        rL1.setContent("React construye interfaces mediante componentes reutilizables escritos con JSX...");
        rL1.setType("TEXT");
        rL1.setCourse(reactCourse);

        lessonRepository.save(rL1);

        Quiz rQuiz = new Quiz();
        rQuiz.setQuestion("¿Qué extensión de sintaxis usan los componentes de React?");
        rQuiz.setOptionA("JSX");
        rQuiz.setOptionB("TSX");
        rQuiz.setOptionC("XML");
        rQuiz.setCorrectAnswer("A");
        rQuiz.setCourse(reactCourse);

        quizRepository.save(rQuiz);

        // Curso 6: Bases de datos SQL
        Course sqlCourse = new Course();
        sqlCourse.setTitle("Bases de datos SQL");
        sqlCourse.setDescription("Aprende modelado relacional, consultas SQL, joins, índices y buenas prácticas con bases de datos.");
        sqlCourse.setImageUrl("https://img.icons8.com/color/144/database.png");
        sqlCourse.setPrice(0.0);
        sqlCourse.setAuthor(teacher);
        courseRepository.save(sqlCourse);

        Lesson sqlL1 = new Lesson();
        sqlL1.setTitle("SELECT, WHERE y JOINs");
        sqlL1.setContent("La sentencia SELECT es la base de cualquier consulta SQL. Con WHERE filtras registros y con JOINs combinas tablas...");
        sqlL1.setType("TEXT");
        sqlL1.setCourse(sqlCourse);

        Lesson sqlL2 = new Lesson();
        sqlL2.setTitle("Diseño de esquemas relacionales");
        sqlL2.setContent("https://www.youtube.com/embed/dQw4w9WgXcQ");
        sqlL2.setType("VIDEO");
        sqlL2.setCourse(sqlCourse);

        lessonRepository.saveAll(Arrays.asList(sqlL1, sqlL2));

        Quiz sqlQuiz = new Quiz();
        sqlQuiz.setQuestion("¿Qué cláusula SQL se usa para combinar registros de dos tablas?");
        sqlQuiz.setOptionA("JOIN");
        sqlQuiz.setOptionB("MERGE");
        sqlQuiz.setOptionC("UNION");
        sqlQuiz.setCorrectAnswer("A");
        sqlQuiz.setCourse(sqlCourse);

        quizRepository.save(sqlQuiz);

        // Curso 7: Docker y Kubernetes
        Course dockerCourse = new Course();
        dockerCourse.setTitle("Docker y Kubernetes");
        dockerCourse.setDescription("Domina la contenedorización con Docker y la orquestación con Kubernetes para desplegar aplicaciones escalables.");
        dockerCourse.setImageUrl("https://img.icons8.com/color/144/docker.png");
        dockerCourse.setPrice(64.99);
        dockerCourse.setAuthor(teacher);
        courseRepository.save(dockerCourse);

        Lesson dL1 = new Lesson();
        dL1.setTitle("Imágenes y contenedores Docker");
        dL1.setContent("Docker empaqueta aplicaciones con sus dependencias en contenedores ligeros y portables...");
        dL1.setType("TEXT");
        dL1.setCourse(dockerCourse);

        lessonRepository.save(dL1);

        Quiz dQuiz = new Quiz();
        dQuiz.setQuestion("¿Qué archivo define cómo se construye una imagen Docker?");
        dQuiz.setOptionA("Dockerfile");
        dQuiz.setOptionB("docker-compose.yml");
        dQuiz.setOptionC("Containerfile");
        dQuiz.setCorrectAnswer("A");
        dQuiz.setCourse(dockerCourse);

        quizRepository.save(dQuiz);

        // Curso 8: Git y GitHub
        Course gitCourse = new Course();
        gitCourse.setTitle("Git y GitHub");
        gitCourse.setDescription("Aprende control de versiones con Git y colaboración en equipo con GitHub: branches, pull requests y más.");
        gitCourse.setImageUrl("https://img.icons8.com/color/144/git.png");
        gitCourse.setPrice(0.0);
        gitCourse.setAuthor(teacher);
        courseRepository.save(gitCourse);

        Lesson gL1 = new Lesson();
        gL1.setTitle("Fundamentos de Git");
        gL1.setContent("Git es un sistema de control de versiones distribuido que rastrea cambios en tu código...");
        gL1.setType("TEXT");
        gL1.setCourse(gitCourse);

        Lesson gL2 = new Lesson();
        gL2.setTitle("Trabajo colaborativo con Pull Requests");
        gL2.setContent("https://www.youtube.com/embed/dQw4w9WgXcQ");
        gL2.setType("VIDEO");
        gL2.setCourse(gitCourse);

        lessonRepository.saveAll(Arrays.asList(gL1, gL2));

        Quiz gQuiz = new Quiz();
        gQuiz.setQuestion("¿Qué comando de Git crea una copia independiente del código para trabajar en paralelo?");
        gQuiz.setOptionA("branch");
        gQuiz.setOptionB("fork");
        gQuiz.setOptionC("clone");
        gQuiz.setCorrectAnswer("A");
        gQuiz.setCourse(gitCourse);

        quizRepository.save(gQuiz);

        // Curso 9: HTML y CSS avanzado
        Course htmlCourse = new Course();
        htmlCourse.setTitle("HTML y CSS avanzado");
        htmlCourse.setDescription("Lleva tu maquetación al siguiente nivel: Grid, Flexbox, animaciones, variables CSS y responsive design.");
        htmlCourse.setImageUrl("https://img.icons8.com/color/144/html-5.png");
        htmlCourse.setPrice(29.99);
        htmlCourse.setAuthor(teacher);
        courseRepository.save(htmlCourse);

        Lesson hL1 = new Lesson();
        hL1.setTitle("CSS Grid y Flexbox");
        hL1.setContent("Grid y Flexbox son los dos sistemas de layout modernos de CSS. Grid es bidimensional, Flexbox unidimensional...");
        hL1.setType("TEXT");
        hL1.setCourse(htmlCourse);

        lessonRepository.save(hL1);

        Quiz hQuiz = new Quiz();
        hQuiz.setQuestion("¿Cuál es la diferencia principal entre Flexbox y Grid?");
        hQuiz.setOptionA("Grid es bidimensional, Flexbox unidimensional");
        hQuiz.setOptionB("Flexbox es más moderno que Grid");
        hQuiz.setOptionC("Grid solo funciona en navegadores móviles");
        hQuiz.setCorrectAnswer("A");
        hQuiz.setCourse(htmlCourse);

        quizRepository.save(hQuiz);

        // Curso 10: Node.js backend
        Course nodeCourse = new Course();
        nodeCourse.setTitle("Node.js backend");
        nodeCourse.setDescription("Construye APIs REST escalables con Node.js, Express, bases de datos y autenticación JWT.");
        nodeCourse.setImageUrl("https://img.icons8.com/color/144/nodejs.png");
        nodeCourse.setPrice(49.99);
        nodeCourse.setAuthor(teacher);
        courseRepository.save(nodeCourse);

        Lesson nL1 = new Lesson();
        nL1.setTitle("Express y rutas REST");
        nL1.setContent("Express es el framework web más popular para Node.js. Con él defines rutas, middleware y manejadores HTTP...");
        nL1.setType("TEXT");
        nL1.setCourse(nodeCourse);

        Lesson nL2 = new Lesson();
        nL2.setTitle("Autenticación con JWT");
        nL2.setContent("https://www.youtube.com/embed/dQw4w9WgXcQ");
        nL2.setType("VIDEO");
        nL2.setCourse(nodeCourse);

        lessonRepository.saveAll(Arrays.asList(nL1, nL2));

        Quiz nQuiz = new Quiz();
        nQuiz.setQuestion("¿Qué middleware de Express se usa para procesar JSON en el body de las peticiones?");
        nQuiz.setOptionA("express.json()");
        nQuiz.setOptionB("express.urlencoded()");
        nQuiz.setOptionC("bodyParser.json()");
        nQuiz.setCorrectAnswer("A");
        nQuiz.setCourse(nodeCourse);

        quizRepository.save(nQuiz);

        // Curso 11: Angular moderno
        Course ngCourse = new Course();
        ngCourse.setTitle("Angular moderno");
        ngCourse.setDescription("Aprende Angular 19 con standalone components, signals, control flow y nueva sintaxis moderna.");
        ngCourse.setImageUrl("https://img.icons8.com/color/144/angularjs.png");
        ngCourse.setPrice(0.0);
        ngCourse.setAuthor(teacher);
        courseRepository.save(ngCourse);

        Lesson aL1 = new Lesson();
        aL1.setTitle("Standalone components y signals");
        aL1.setContent("Angular 19 introduce los standalone components como estándar, eliminando la necesidad de NgModules. Las signals ofrecen reactividad fina...");
        aL1.setType("TEXT");
        aL1.setCourse(ngCourse);

        lessonRepository.save(aL1);

        Quiz aQuiz = new Quiz();
        aQuiz.setQuestion("¿Qué función de Angular permite crear estado reactivo sin Zone.js?");
        aQuiz.setOptionA("signal()");
        aQuiz.setOptionB("BehaviorSubject");
        aQuiz.setOptionC("async pipe");
        aQuiz.setCorrectAnswer("A");
        aQuiz.setCourse(ngCourse);

        quizRepository.save(aQuiz);

        // Curso 12: Ciberseguridad
        Course secCourse = new Course();
        secCourse.setTitle("Ciberseguridad");
        secCourse.setDescription("Protege sistemas y datos: cifrado, análisis de vulnerabilidades, OWASP Top 10, y buenas prácticas de seguridad.");
        secCourse.setImageUrl("https://img.icons8.com/color/144/cyber-security.png");
        secCourse.setPrice(69.99);
        secCourse.setAuthor(teacher);
        courseRepository.save(secCourse);

        Lesson secL1 = new Lesson();
        secL1.setTitle("OWASP Top 10 y vulnerabilidades web");
        secL1.setContent("El OWASP Top 10 recoge las vulnerabilidades más críticas en aplicaciones web: inyección SQL, XSS, CSRF...");
        secL1.setType("TEXT");
        secL1.setCourse(secCourse);

        lessonRepository.save(secL1);

        Quiz secQuiz = new Quiz();
        secQuiz.setQuestion("¿Qué vulnerabilidad permite inyectar código malicioso en páginas web vistas por otros usuarios?");
        secQuiz.setOptionA("XSS (Cross-Site Scripting)");
        secQuiz.setOptionB("Inyección SQL");
        secQuiz.setOptionC("CSRF");
        secQuiz.setCorrectAnswer("A");
        secQuiz.setCourse(secCourse);

        quizRepository.save(secQuiz);

        // Curso 13: Inteligencia Artificial
        Course aiCourse = new Course();
        aiCourse.setTitle("Inteligencia Artificial");
        aiCourse.setDescription("Introducción práctica a la IA: machine learning, redes neuronales, procesamiento de lenguaje natural y modelos generativos.");
        aiCourse.setImageUrl("https://img.icons8.com/color/144/artificial-intelligence.png");
        aiCourse.setPrice(59.99);
        aiCourse.setAuthor(teacher);
        courseRepository.save(aiCourse);

        Lesson aiL1 = new Lesson();
        aiL1.setTitle("Machine Learning: aprendizaje supervisado");
        aiL1.setContent("El aprendizaje supervisado entrena modelos con datos etiquetados. Algoritmos comunes: regresión lineal, árboles de decisión, SVM...");
        aiL1.setType("TEXT");
        aiL1.setCourse(aiCourse);

        Lesson aiL2 = new Lesson();
        aiL2.setTitle("Redes neuronales y deep learning");
        aiL2.setContent("https://www.youtube.com/embed/dQw4w9WgXcQ");
        aiL2.setType("VIDEO");
        aiL2.setCourse(aiCourse);

        lessonRepository.saveAll(Arrays.asList(aiL1, aiL2));

        Quiz aiQuiz = new Quiz();
        aiQuiz.setQuestion("¿Qué tipo de aprendizaje usa datos etiquetados para entrenar modelos?");
        aiQuiz.setOptionA("Aprendizaje supervisado");
        aiQuiz.setOptionB("Aprendizaje no supervisado");
        aiQuiz.setOptionC("Aprendizaje por refuerzo");
        aiQuiz.setCorrectAnswer("A");
        aiQuiz.setCourse(aiCourse);

        quizRepository.save(aiQuiz);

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

        // Enrollments for teacher's courses (so teacher dashboard has data)
        User studentForTeacher = userRepository.findByEmail("user@emai.com").orElse(null);
        if (studentForTeacher != null && teacher != null) {
            List<Course> teacherCourses = courseRepository.findByAuthorId(teacher.getId());
            if (teacherCourses != null) {
                for (int i = 0; i < Math.min(3, teacherCourses.size()); i++) {
                    Course tc = teacherCourses.get(i);
                    if (!enrollmentRepository.existsByUserIdAndCourseId(studentForTeacher.getId(), tc.getId())) {
                        Enrollment enroll = new Enrollment();
                        enroll.setUser(studentForTeacher);
                        enroll.setCourse(tc);
                        enroll.setEnrolledAt(LocalDateTime.now().minusDays((long) (Math.random() * 60)));
                        enrollmentRepository.save(enroll);
                    }
                }
                // Certificates for completed courses
                if (!teacherCourses.isEmpty()) {
                    Course firstTc = teacherCourses.get(0);
                    if (!certificateRepository.findByUserIdAndCourseId(studentForTeacher.getId(), firstTc.getId()).isPresent()) {
                        Certificate cert = new Certificate();
                        cert.setUser(studentForTeacher);
                        cert.setCourse(firstTc);
                        cert.setIssuedAt(LocalDateTime.now().minusDays(2));
                        cert.setCertificateCode("CERT-TEACHER-" + firstTc.getId());
                        cert.setFinalGrade(92.0);
                        certificateRepository.save(cert);
                    }
                }
            }
        }

        System.out.println("Cursos, lecciones, quizzes, progreso y certificados cargados exitosamente.");
    }
}
