package com.budget.controller;
import com.budget.dto.*; import com.budget.entity.User; import com.budget.service.HouseholdService; import jakarta.validation.Valid; import org.springframework.http.HttpStatus; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/households") public class HouseholdController{
 private final HouseholdService service; public HouseholdController(HouseholdService s){service=s;}
 @GetMapping public List<HouseholdResponse> list(Authentication a){return service.list((User)a.getPrincipal());}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public HouseholdResponse create(Authentication a,@Valid @RequestBody HouseholdRequest r){return service.create((User)a.getPrincipal(),r);}
 @GetMapping("/{id}/members") public List<MemberResponse> members(Authentication a,@PathVariable Long id){return service.listMembers((User)a.getPrincipal(),id);}
 @PostMapping("/{id}/members") @ResponseStatus(HttpStatus.CREATED) public MemberResponse addMember(Authentication a,@PathVariable Long id,@Valid @RequestBody MemberRequest r){return service.addMember((User)a.getPrincipal(),id,r);}
 @DeleteMapping("/{id}/members/{memberId}") @ResponseStatus(HttpStatus.NO_CONTENT) public void removeMember(Authentication a,@PathVariable Long id,@PathVariable Long memberId){service.removeMember((User)a.getPrincipal(),id,memberId);}
}
