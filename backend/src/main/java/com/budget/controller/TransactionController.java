package com.budget.controller;

import com.budget.dto.TransactionRequest;
import com.budget.dto.TransactionResponse;
import com.budget.entity.User;
import com.budget.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.time.LocalDate;
import com.budget.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionService service;
    public TransactionController(TransactionService service) { this.service = service; }
    @GetMapping public Page<TransactionResponse> list(Authentication auth,
            @RequestParam(required=false) TransactionType type,@RequestParam(required=false) Long categoryId,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="25") int size) {
        return service.search((User)auth.getPrincipal(),type,categoryId,from,to,page,size);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse create(Authentication auth, @Valid @RequestBody TransactionRequest request) { return service.create((User) auth.getPrincipal(), request); }
    @PutMapping("/{id}")
    public TransactionResponse update(Authentication auth, @PathVariable Long id, @Valid @RequestBody TransactionRequest request) { return service.update((User) auth.getPrincipal(), id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication auth, @PathVariable Long id) { service.delete((User) auth.getPrincipal(), id); }
}
