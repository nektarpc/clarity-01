package com.budget.controller;

import com.budget.dto.CategoryResponse;
import com.budget.dto.DashboardResponse;
import com.budget.entity.TransactionType;
import com.budget.entity.User;
import com.budget.service.TransactionService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class DashboardController {
    private final TransactionService service;
    public DashboardController(TransactionService service) { this.service = service; }
    @GetMapping("/api/dashboard") public DashboardResponse dashboard(Authentication auth) { return service.dashboard((User) auth.getPrincipal()); }
    @GetMapping("/api/categories") public List<CategoryResponse> categories(Authentication auth, @RequestParam TransactionType type) {
        return service.categories((User) auth.getPrincipal(), type);
    }
}
