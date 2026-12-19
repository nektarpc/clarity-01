package com.budget.service;

import com.budget.dto.*;
import com.budget.entity.*;
import com.budget.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class GoalService {
    private final SavingsGoalRepository goals;
    private final HouseholdRepository households;
    private final HouseholdMemberRepository members;

    public GoalService(SavingsGoalRepository goals, HouseholdRepository households, HouseholdMemberRepository members) {
        this.goals = goals; this.households = households; this.members = members;
    }

    @Transactional(readOnly = true)
    public List<GoalResponse> list(User user) {
        List<Long> ids = householdIds(user);
        var result = ids.isEmpty() ? goals.findAllByOwnerAndHouseholdIsNullOrderByDeadlineAsc(user) : goals.findVisible(user.getId(), ids);
        return result.stream().map(this::response).toList();
    }

    @Transactional
    public GoalResponse create(User user, GoalRequest request) {
        return response(goals.save(new SavingsGoal(user, household(user, request.householdId()), request.title().trim(),
                request.description(), request.targetAmount(), request.deadline())));
    }

    @Transactional
    public GoalResponse update(User user, Long id, GoalRequest request) {
        SavingsGoal goal = findEditable(user, id);
        goal.update(household(user, request.householdId()), request.title().trim(), request.description(), request.targetAmount(), request.deadline());
        return response(goal);
    }

    @Transactional
    public GoalResponse contribute(User user, Long id, ContributionRequest request) {
        SavingsGoal goal = findVisible(user, id);
        if (!"ACTIVE".equals(goal.getStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Goal is not active");
        goal.contribute(request.amount());
        return response(goal);
    }

    @Transactional
    public void delete(User user, Long id) { goals.delete(findEditable(user, id)); }

    private SavingsGoal findVisible(User user, Long id) {
        List<Long> ids = householdIds(user);
        return ids.isEmpty() ? goals.findByIdAndOwnerAndHouseholdIsNull(id,user).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND))
                : goals.findVisibleById(id, user.getId(), ids).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private Household household(User user, Long id) {
        if (id == null) return null;
        Household household = households.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!members.existsByHouseholdAndUser(household, user)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not a member of this household");
        return household;
    }

    private SavingsGoal findEditable(User user,Long id){SavingsGoal goal=findVisible(user,id);if(goal.getHousehold()!=null&&!goal.getOwner().getId().equals(user.getId())){var member=members.findByHouseholdAndUser(goal.getHousehold(),user).orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN));if(!"ADMIN".equals(member.getRole()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only the creator or household admin can edit a shared goal");}return goal;}

    private List<Long> householdIds(User user) { return members.findAllByUser(user).stream().map(m -> m.getHousehold().getId()).toList(); }
    private GoalResponse response(SavingsGoal goal) {
        BigDecimal progress = goal.getCurrentSavedAmount().multiply(BigDecimal.valueOf(100)).divide(goal.getTargetAmount(), 2, RoundingMode.HALF_UP);
        return new GoalResponse(goal.getId(), goal.getTitle(), goal.getDescription(), goal.getTargetAmount(), goal.getCurrentSavedAmount(), progress, goal.getDeadline(), goal.getStatus(), goal.getHousehold()==null?null:goal.getHousehold().getId());
    }
}
