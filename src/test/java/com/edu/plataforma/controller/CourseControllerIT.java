package com.edu.plataforma.controller;

import com.edu.plataforma.dto.CourseRequest;
import com.edu.plataforma.dto.CourseSummary;
import com.edu.plataforma.model.Course;
import com.edu.plataforma.service.CourseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class CourseControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourseService courseService;

    @Autowired
    private ObjectMapper objectMapper;

    private Course course;

    @BeforeEach
    void setUp() {
        course = new Course();
        course.setId(1L);
        course.setTitle("Java Programming");
        course.setDescription("Master Java");
    }

    @Test
    void getAllCourses_ShouldReturnPage() throws Exception {
        Pageable pageable = PageRequest.of(0, 8);
        CourseSummary summary = new CourseSummary();
        summary.setId(1L);
        summary.setTitle("Java Programming");
        Page<CourseSummary> page = new PageImpl<>(List.of(summary), pageable, 1);

        when(courseService.findAll(any(Pageable.class), isNull())).thenReturn(page);

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Java Programming"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getCourseById_ShouldReturnCourse() throws Exception {
        when(courseService.findById(1L)).thenReturn(Optional.of(course));

        mockMvc.perform(get("/api/courses/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java Programming"));
    }

    @Test
    void createCourse_ShouldReturnCreatedCourse() throws Exception {
        CourseRequest request = new CourseRequest();
        request.setTitle("Java Programming");
        request.setDescription("Master Java");
        request.setPrice(49.99);

        when(courseService.save(any(CourseRequest.class), any(Authentication.class))).thenReturn(course);

        mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java Programming"));
    }

    @Test
    void deleteCourse_ShouldReturnNoContent() throws Exception {
        when(courseService.delete(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/courses/1"))
                .andExpect(status().isNoContent());
    }
}
