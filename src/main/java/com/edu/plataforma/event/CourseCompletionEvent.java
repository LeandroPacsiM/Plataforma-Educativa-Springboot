package com.edu.plataforma.event;

import com.edu.plataforma.model.Course;
import com.edu.plataforma.model.User;
import org.springframework.context.ApplicationEvent;

/**
 * Evento que se publica cuando un usuario completa todos los
 * elementos (lecciones + quizzes) de un curso.
 * CertificateService escucha este evento para generar el certificado.
 */
public class CourseCompletionEvent extends ApplicationEvent {

    private final User user;
    private final Course course;

    /**
     * Creates a new CourseCompletionEvent.
     *
     * @param source the object that published the event (typically {@code this})
     * @param user   the user who completed the course
     * @param course the course that was completed
     */
    public CourseCompletionEvent(Object source, User user, Course course) {
        super(source);
        this.user = user;
        this.course = course;
    }

    public User getUser() {
        return user;
    }

    public Course getCourse() {
        return course;
    }
}
