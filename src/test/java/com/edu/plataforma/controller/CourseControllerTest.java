package com.edu.plataforma.controller;

import com.edu.plataforma.dto.CourseSummary;
import com.edu.plataforma.repository.UserRepository;
import com.edu.plataforma.service.CourseService;
import com.edu.plataforma.util.JwtUtil;
import com.edu.plataforma.util.SecurityUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CourseController.class)
@AutoConfigureMockMvc(addFilters = false)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourseService courseService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private SecurityUtils securityUtils;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void getAllCourses_defaultPagination() throws Exception {
        Pageable defaultPageable = PageRequest.of(0, 8);
        CourseSummary summary = new CourseSummary();
        summary.setId(1L);
        summary.setTitle("Java Basics");
        Page<CourseSummary> page = new PageImpl<>(List.of(summary), defaultPageable, 1);

        when(courseService.findAll(any(Pageable.class), isNull())).thenReturn(page);

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].title").value("Java Basics"))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.size").value(8))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.number").value(0));
    }

    @Test
    void getAllCourses_withSearch() throws Exception {
        Pageable pageable = PageRequest.of(0, 8);
        CourseSummary summary = new CourseSummary();
        summary.setId(1L);
        summary.setTitle("Java Basics");
        Page<CourseSummary> page = new PageImpl<>(List.of(summary), pageable, 1);

        when(courseService.findAll(any(Pageable.class), any())).thenReturn(page);

        mockMvc.perform(get("/api/courses").param("search", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Java Basics"));

        verify(courseService).findAll(any(Pageable.class), any());
    }

    @Test
    void getAllCourses_customPageSize() throws Exception {
        Pageable customPageable = PageRequest.of(0, 4);
        CourseSummary s1 = new CourseSummary();
        s1.setId(1L);
        s1.setTitle("Course 1");
        CourseSummary s2 = new CourseSummary();
        s2.setId(2L);
        s2.setTitle("Course 2");
        CourseSummary s3 = new CourseSummary();
        s3.setId(3L);
        s3.setTitle("Course 3");
        CourseSummary s4 = new CourseSummary();
        s4.setId(4L);
        s4.setTitle("Course 4");
        Page<CourseSummary> page = new PageImpl<>(
                List.of(s1, s2, s3, s4), customPageable, 10);

        when(courseService.findAll(any(Pageable.class), isNull())).thenReturn(page);

        mockMvc.perform(get("/api/courses").param("size", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(4))
                .andExpect(jsonPath("$.content.length()").value(4))
                .andExpect(jsonPath("$.totalElements").value(10));
    }
}
