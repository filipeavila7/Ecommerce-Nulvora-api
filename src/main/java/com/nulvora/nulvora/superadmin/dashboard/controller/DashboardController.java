package com.nulvora.nulvora.superadmin.dashboard.controller;

import com.nulvora.nulvora.superadmin.dashboard.dto.response.DashboardResponse;
import com.nulvora.nulvora.superadmin.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard(
            @RequestParam Integer year,
            @RequestParam(required = false) Integer month
    ) {
        return ResponseEntity.ok(
                dashboardService.getDashboard(year, month)
        );
    }
}