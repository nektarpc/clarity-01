package com.budget.service;

import com.budget.dto.*;
import com.budget.entity.*;
import com.budget.repository.CategoryRepository;
import com.budget.repository.FinancialTransactionRepository;
import com.budget.repository.HouseholdRepository;
import com.budget.repository.HouseholdMemberRepository;
import com.budget.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@Service
public class TransactionService {
    private final FinancialTransactionRepository transactions;
    private final CategoryRepository categories;
    private final UserRepository users;
    private final HouseholdRepository households;
    private final HouseholdMemberRepository members;

    public TransactionService(FinancialTransactionRepository transactions, CategoryRepository categories, UserRepository users, HouseholdRepository households, HouseholdMemberRepository members) {
        this.transactions = transactions; this.categories = categories; this.users = users; this.households=households;this.members=members;
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> list(User owner) {
        var ids=householdIds(owner);var found=ids.isEmpty()?transactions.findAllByOwnerAndHouseholdIsNullOrderByTransactionDateDescCreatedAtDesc(owner):transactions.findVisible(owner.getId(),ids);
        return found.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> search(User owner, TransactionType type, Long categoryId, LocalDate from, LocalDate to, int page, int size) {
        if (from != null && to != null && from.isAfter(to)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"from must not be after to");
        int safePage=Math.max(0,page),safeSize=Math.max(1,Math.min(size,100));
        Collection<Long> ids=householdIds(owner);if(ids.isEmpty())ids=List.of(-1L);
        return transactions.searchVisible(owner.getId(),ids,type,categoryId,from,to,PageRequest.of(safePage,safeSize,Sort.by(Sort.Direction.DESC,"transactionDate")))
                .map(this::toResponse);
    }

    @Transactional
    public TransactionResponse create(User owner, TransactionRequest request) {
        Category category = categoryFor(owner, request.categoryId(), request.type());
        var transaction = new FinancialTransaction(owner, household(owner,request.householdId()), category, request.type(), request.amount(), request.description().trim(), request.transactionDate());
        return toResponse(transactions.save(transaction));
    }

    @Transactional
    public TransactionResponse update(User owner, Long id, TransactionRequest request) {
        var transaction = findEditableTransaction(owner,id);
        transaction.update(household(owner,request.householdId()), categoryFor(owner, request.categoryId(), request.type()), request.type(), request.amount(), request.description().trim(), request.transactionDate());
        return toResponse(transaction);
    }

    @Transactional
    public void delete(User owner, Long id) {
        var transaction = findEditableTransaction(owner,id);
        transactions.delete(transaction);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> categories(User owner, TransactionType type) {
        return categories.findByTransactionTypeAndOwnerIsNullOrTransactionTypeAndOwner(type, type, owner)
                .stream().map(c -> new CategoryResponse(c.getId(), c.getName(), c.getTransactionType())).toList();
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard(User owner) {
        YearMonth month = YearMonth.now();
        var income = sumVisible(owner,TransactionType.INCOME,month.atDay(1),month.atEndOfMonth());
        var expenses = sumVisible(owner,TransactionType.EXPENSE,month.atDay(1),month.atEndOfMonth());
        var ids=householdIds(owner);var recent=ids.isEmpty()?transactions.findTop8ByOwnerAndHouseholdIsNullOrderByTransactionDateDescCreatedAtDesc(owner):transactions.findRecentVisible(owner.getId(),ids,org.springframework.data.domain.PageRequest.of(0,8));
        return new DashboardResponse(month.toString(), income, expenses, income.subtract(expenses),
                recent.stream().map(this::toResponse).toList());
    }

    private java.util.List<Long> householdIds(User user){return members.findAllByUser(user).stream().map(m->m.getHousehold().getId()).toList();}
    private java.math.BigDecimal sumVisible(User user,TransactionType type,LocalDate from,LocalDate to){var ids=householdIds(user);return ids.isEmpty()?transactions.sumPersonal(user.getId(),type,from,to):transactions.sumVisible(user.getId(),type,from,to,ids);}
    private Household household(User user,Long id){if(id==null)return null;Household h=households.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(!members.existsByHouseholdAndUser(h,user))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You are not a member of this household");return h;}
    private FinancialTransaction findVisibleTransaction(User user,Long id){List<Long> ids=householdIds(user);return ids.isEmpty()?transactions.findByIdAndOwnerAndHouseholdIsNull(id,user).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND)):transactions.findByIdAndHousehold_IdIn(id,ids).or(()->transactions.findByIdAndOwnerAndHouseholdIsNull(id,user)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
    private FinancialTransaction findEditableTransaction(User user,Long id){FinancialTransaction transaction=findVisibleTransaction(user,id);if(transaction.getHousehold()!=null&&!transaction.getOwner().getId().equals(user.getId())){var membership=members.findByHouseholdAndUser(transaction.getHousehold(),user).orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN));if(!"ADMIN".equals(membership.getRole()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only the creator or household admin can change a shared transaction");}return transaction;}

    private Category categoryFor(User owner, Long categoryId, TransactionType type) {
        Category category = categories.findByIdAndTransactionType(categoryId, type)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category does not match transaction type"));
        if (category.getOwner() != null && !category.getOwner().getId().equals(owner.getId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Category is not available to this user");
        return category;
    }

    private TransactionResponse toResponse(FinancialTransaction t) {
        return new TransactionResponse(t.getId(), t.getType(), t.getAmount(), t.getDescription(), t.getTransactionDate(),
                t.getCategory().getId(), t.getCategory().getName(), t.getHousehold()==null?null:t.getHousehold().getId(), t.getHousehold()==null?null:t.getHousehold().getName());
    }
}
