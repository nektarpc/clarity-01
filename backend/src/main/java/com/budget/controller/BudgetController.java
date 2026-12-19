package com.budget.controller;
import com.budget.dto.*; import com.budget.entity.User; import com.budget.service.BudgetService; import jakarta.validation.Valid; import org.springframework.format.annotation.DateTimeFormat; import org.springframework.http.HttpStatus; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import java.time.LocalDate; import java.util.List;
@RestController @RequestMapping("/api/budgets") public class BudgetController{
 private final BudgetService service; public BudgetController(BudgetService s){service=s;}
 @GetMapping public List<BudgetResponse> list(Authentication a,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate month){return service.list((User)a.getPrincipal(),month);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public BudgetResponse create(Authentication a,@Valid @RequestBody BudgetRequest r){return service.create((User)a.getPrincipal(),r);}
 @PutMapping("/{id}") public BudgetResponse update(Authentication a,@PathVariable Long id,@Valid @RequestBody BudgetRequest r){return service.update((User)a.getPrincipal(),id,r);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(Authentication a,@PathVariable Long id){service.delete((User)a.getPrincipal(),id);}
}
