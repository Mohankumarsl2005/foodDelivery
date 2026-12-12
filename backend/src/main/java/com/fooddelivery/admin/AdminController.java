package com.fooddelivery.admin.controller;

import com.fooddelivery.admin.service.AdminService;
import com.fooddelivery.admin.service.AdminService.AdminStatsResponse;
import com.fooddelivery.order.dto.OrderResponse;
import com.fooddelivery.user.dto.UserResponse;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

/** Admin-only endpoints (guarded by SecurityConfig: role ADMIN). */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/stats")
    public AdminStatsResponse getStats() {
        return adminService.getStats();
    }

    @GetMapping("/users")
    public List<UserResponse> getAllUsers() {
        return adminService.getAllUsers();
    }

    @PatchMapping("/users/{id}/enabled")
    public UserResponse setUserEnabled(
            @PathVariable Long id,
            @RequestParam boolean enabled) {
        return adminService.setUserEnabled(id, enabled);
    }

    @GetMapping("/orders")
    public List<OrderResponse> getAllOrders() {
        return adminService.getAllOrders();
    }
}
