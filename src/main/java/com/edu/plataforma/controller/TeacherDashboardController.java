package com.edu.plataforma.controller;

import com.edu.plataforma.service.TeacherDashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/teacher")
public class TeacherDashboardController {

    private final TeacherDashboardService teacherDashboardService;

    public TeacherDashboardController(TeacherDashboardService teacherDashboardService) {
        this.teacherDashboardService = teacherDashboardService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard(Authentication auth) {
        Map<String, Object> data = teacherDashboardService.getDashboardData(auth);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/courses")
    public ResponseEntity<Map<String, Object>> courses(Authentication auth) {
        Map<String, Object> data = teacherDashboardService.getCoursesData(auth);
        return ResponseEntity.ok(data);
    }
}
