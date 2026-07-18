package com.edu.plataforma.service;

import org.springframework.security.core.Authentication;
import java.util.Map;

public interface TeacherDashboardService {
    Map<String, Object> getDashboardData(Authentication auth);
    Map<String, Object> getCoursesData(Authentication auth);
}
