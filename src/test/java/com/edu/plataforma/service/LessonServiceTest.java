package com.edu.plataforma.service;

import com.edu.plataforma.dto.LessonRequest;
import com.edu.plataforma.model.Course;
import com.edu.plataforma.model.Lesson;
import com.edu.plataforma.repository.CourseRepository;
import com.edu.plataforma.repository.LessonRepository;
import com.edu.plataforma.repository.ProgressRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LessonServiceTest {

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private ProgressRepository progressRepository;

    @InjectMocks
    private LessonServiceImpl lessonService;

    private Lesson lesson;
    private Course course;

    @BeforeEach
    void setUp() {
        course = new Course();
        course.setId(1L);
        course.setTitle("Test Course");

        lesson = new Lesson();
        lesson.setId(1L);
        lesson.setTitle("Lesson 1");
        lesson.setContent("Content for lesson 1");
        lesson.setType("TEXT");
        lesson.setCourse(course);
    }

    @Test
    void findAll_ShouldReturnList() {
        when(lessonRepository.findAll()).thenReturn(Arrays.asList(lesson));
        List<Lesson> result = lessonService.findAll();
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    void findById_ShouldReturnLesson() {
        when(lessonRepository.findById(1L)).thenReturn(Optional.of(lesson));
        Optional<Lesson> result = lessonService.findById(1L);
        assertTrue(result.isPresent());
        assertEquals("Lesson 1", result.get().getTitle());
    }

    @Test
    void save_ShouldReturnSavedLesson() {
        LessonRequest request = new LessonRequest();
        request.setTitle("Lesson 1");
        request.setContent("Content for lesson 1");
        request.setType("TEXT");
        request.setCourseId(1L);

        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(lessonRepository.save(any(Lesson.class))).thenReturn(lesson);

        Lesson result = lessonService.save(request);
        assertNotNull(result);
        assertEquals("Lesson 1", result.getTitle());
    }

    @Test
    void update_ShouldReturnUpdatedLesson() {
        LessonRequest request = new LessonRequest();
        request.setTitle("Updated Lesson 1");

        when(lessonRepository.findById(1L)).thenReturn(Optional.of(lesson));
        when(lessonRepository.save(any(Lesson.class))).thenReturn(lesson);

        Lesson result = lessonService.update(1L, request);
        assertNotNull(result);
        assertEquals("Updated Lesson 1", result.getTitle());
    }

    @Test
    void delete_ShouldReturnTrueWhenExists() {
        when(lessonRepository.existsById(1L)).thenReturn(true);
        boolean result = lessonService.delete(1L);
        assertTrue(result);
        verify(progressRepository, times(1)).deleteByLessonId(1L);
        verify(lessonRepository, times(1)).deleteById(1L);
    }
}
