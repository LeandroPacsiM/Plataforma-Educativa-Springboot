package com.edu.plataforma.controller;

import com.edu.plataforma.model.Certificate;
import com.edu.plataforma.service.CertificateService;
import com.edu.plataforma.service.DashboardService;
import com.edu.plataforma.service.ProgressService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardRestController {

    private final DashboardService dashboardService;
    private final ProgressService progressService;
    private final CertificateService certificateService;

    public DashboardRestController(DashboardService dashboardService,
                                   ProgressService progressService,
                                   CertificateService certificateService) {
        this.dashboardService = dashboardService;
        this.progressService = progressService;
        this.certificateService = certificateService;
    }

    @GetMapping("/home")
    public ResponseEntity<Map<String, Object>> home(Authentication auth) {
        Map<String, Object> data = dashboardService.getHomeData(auth);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/progress")
    public ResponseEntity<Map<String, Object>> progress(Authentication auth) {
        Map<String, Object> data = progressService.getProgressData(auth);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/certificates")
    public ResponseEntity<List<Certificate>> certificates(Authentication auth) {
        List<Certificate> certs = certificateService.getUserCertificates(auth);
        return ResponseEntity.ok(certs);
    }
}
