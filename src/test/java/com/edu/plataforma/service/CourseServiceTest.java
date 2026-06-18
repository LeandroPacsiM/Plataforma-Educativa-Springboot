package com.edu.plataforma.service;

import com.edu.plataforma.dto.CourseRequest;
import com.edu.plataforma.model.Course;
import com.edu.plataforma.model.User;
import com.edu.plataforma.repository.CourseRepository;
import com.edu.plataforma.repository.ProgressRepository;
import com.edu.plataforma.util.SecurityUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserService userService;

    @Mock
    private LessonService lessonService;

    @Mock
    private QuizService quizService;

    @Mock
    private ProgressRepository progressRepository;

    @Mock
    private SecurityUtils securityUtils;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private CourseServiceImpl courseService;

    private Course course;
    private User teacher;

    @BeforeEach
    void setUp() {
        teacher = new User();
        teacher.setId(1L);
        teacher.setEmail("teacher@test.com");
        teacher.setName("Teacher");

        course = new Course();
        course.setId(1L);
        course.setTitle("Java Basics");
        course.setDescription("Learn Java from scratch");
    }

    @Test
    void findAll_ShouldReturnList() {
        when(courseRepository.findAll()).thenReturn(Arrays.asList(course));
        List<Course> result = courseService.findAll();
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    void findById_ShouldReturnCourse() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        Optional<Course> result = courseService.findById(1L);
        assertTrue(result.isPresent());
        assertEquals("Java Basics", result.get().getTitle());
    }

    @Test
    void save_ShouldReturnSavedCourse() {
        CourseRequest request = new CourseRequest();
        request.setTitle("Java Basics");
        request.setDescription("Learn Java from scratch");

        when(securityUtils.getAuthenticatedUser(authentication)).thenReturn(teacher);
        when(courseRepository.save(any(Course.class))).thenReturn(course);
        Course result = courseService.save(request, authentication);
        assertNotNull(result);
        assertEquals("Java Basics", result.getTitle());
        verify(securityUtils).getAuthenticatedUser(authentication);
    }

    @Test
    void update_ShouldReturnUpdatedCourse() {
        CourseRequest request = new CourseRequest();
        request.setTitle("Java Advanced");
        request.setDescription("Deeper Java concepts");

        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(courseRepository.save(any(Course.class))).thenReturn(course);

        Course result = courseService.update(1L, request);
        assertNotNull(result);
        assertEquals("Java Advanced", result.getTitle());
    }

    @Test
    void delete_ShouldReturnTrueWhenExists() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        boolean result = courseService.delete(1L);
        assertTrue(result);
        verify(courseRepository, times(1)).delete(course);
    }
}
