package com.budget.controller;
import com.budget.dto.*; import com.budget.entity.User; import com.budget.service.GoalService; import jakarta.validation.Valid; import org.springframework.http.HttpStatus; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/goals") public class GoalController{
 private final GoalService service; public GoalController(GoalService s){service=s;}
 @GetMapping public List<GoalResponse> list(Authentication a){return service.list((User)a.getPrincipal());}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public GoalResponse create(Authentication a,@Valid @RequestBody GoalRequest r){return service.create((User)a.getPrincipal(),r);}
 @PutMapping("/{id}") public GoalResponse update(Authentication a,@PathVariable Long id,@Valid @RequestBody GoalRequest r){return service.update((User)a.getPrincipal(),id,r);}
 @PostMapping("/{id}/contributions") public GoalResponse contribute(Authentication a,@PathVariable Long id,@Valid @RequestBody ContributionRequest r){return service.contribute((User)a.getPrincipal(),id,r);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(Authentication a,@PathVariable Long id){service.delete((User)a.getPrincipal(),id);}
}
