package com.edu.plataforma.service;

import org.springframework.security.core.Authentication;

import java.util.Map;

/**
 * Service interface for dashboard data operations.
 */
public interface DashboardService {

    Map<String, Object> getHomeData(Authentication auth);
}
