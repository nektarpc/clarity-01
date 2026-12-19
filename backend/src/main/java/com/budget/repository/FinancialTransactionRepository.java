package com.budget.repository;

import com.budget.entity.FinancialTransaction;
import com.budget.entity.TransactionType;
import com.budget.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FinancialTransactionRepository extends JpaRepository<FinancialTransaction, Long> {
    List<FinancialTransaction> findAllByOwnerOrderByTransactionDateDescCreatedAtDesc(User owner);
    List<FinancialTransaction> findAllByOwnerAndHouseholdIsNullOrderByTransactionDateDescCreatedAtDesc(User owner);
    @Query("select t from FinancialTransaction t where ((t.owner.id=:ownerId and t.household is null) or t.household.id in :householdIds) and (:type is null or t.type=:type) and (:categoryId is null or t.category.id=:categoryId) and (:fromDate is null or t.transactionDate>=:fromDate) and (:toDate is null or t.transactionDate<=:toDate)")
    Page<FinancialTransaction> searchVisible(@Param("ownerId")Long ownerId,@Param("householdIds")Collection<Long> householdIds,
            @Param("type")TransactionType type,@Param("categoryId")Long categoryId,@Param("fromDate")LocalDate fromDate,@Param("toDate")LocalDate toDate,Pageable pageable);
    Optional<FinancialTransaction> findByIdAndOwner(Long id, User owner);
    Optional<FinancialTransaction> findByIdAndOwnerAndHouseholdIsNull(Long id,User owner);
    Optional<FinancialTransaction> findByIdAndHousehold_IdIn(Long id,Collection<Long> householdIds);
    @Query("select coalesce(sum(t.amount), 0) from FinancialTransaction t where t.owner.id = :ownerId and t.type = :type and t.transactionDate between :start and :end")
    BigDecimal sumForPeriod(@Param("ownerId") Long ownerId, @Param("type") TransactionType type,
                            @Param("start") LocalDate start, @Param("end") LocalDate end);
    @Query("select coalesce(sum(t.amount), 0) from FinancialTransaction t where t.owner.id = :ownerId and t.household is null and t.type = :type and t.transactionDate between :start and :end and (:categoryId is null or t.category.id = :categoryId)")
    BigDecimal sumForBudget(@Param("ownerId") Long ownerId, @Param("type") TransactionType type,
                            @Param("start") LocalDate start, @Param("end") LocalDate end, @Param("categoryId") Long categoryId);
    @Query("select coalesce(sum(t.amount), 0) from FinancialTransaction t where t.household.id = :householdId and t.type = :type and t.transactionDate between :start and :end and (:categoryId is null or t.category.id = :categoryId)")
    BigDecimal sumForHousehold(@Param("householdId") Long householdId, @Param("type") TransactionType type,
                               @Param("start") LocalDate start, @Param("end") LocalDate end, @Param("categoryId") Long categoryId);
    List<FinancialTransaction> findTop8ByOwnerOrderByTransactionDateDescCreatedAtDesc(User owner);
    List<FinancialTransaction> findTop8ByOwnerAndHouseholdIsNullOrderByTransactionDateDescCreatedAtDesc(User owner);
    @Query("select t from FinancialTransaction t where (t.owner.id = :ownerId and t.household is null) or t.household.id in :householdIds order by t.transactionDate desc, t.createdAt desc")
    List<FinancialTransaction> findVisible(@Param("ownerId") Long ownerId, @Param("householdIds") Collection<Long> householdIds);
    @Query("select coalesce(sum(t.amount), 0) from FinancialTransaction t where t.type = :type and t.transactionDate between :start and :end and ((t.owner.id = :ownerId and t.household is null) or t.household.id in :householdIds)")
    BigDecimal sumVisible(@Param("ownerId") Long ownerId, @Param("type") TransactionType type,
                          @Param("start") LocalDate start, @Param("end") LocalDate end, @Param("householdIds") Collection<Long> householdIds);
    @Query("select t from FinancialTransaction t where (t.owner.id = :ownerId and t.household is null) or t.household.id in :householdIds order by t.transactionDate desc, t.createdAt desc")
    List<FinancialTransaction> findRecentVisible(@Param("ownerId") Long ownerId, @Param("householdIds") Collection<Long> householdIds, org.springframework.data.domain.Pageable pageable);
    @Query("select t.category.name, sum(t.amount) from FinancialTransaction t where t.type = :type and t.transactionDate between :start and :end and ((t.owner.id = :ownerId and t.household is null) or t.household.id in :householdIds) group by t.category.name order by sum(t.amount) desc")
    List<Object[]> visibleCategoryTotals(@Param("ownerId") Long ownerId, @Param("type") TransactionType type,
                                         @Param("start") LocalDate start, @Param("end") LocalDate end, @Param("householdIds") Collection<Long> householdIds);
    @Query("select t.category.name, sum(t.amount) from FinancialTransaction t where t.owner.id = :ownerId and t.type = :type and t.transactionDate between :start and :end group by t.category.name order by sum(t.amount) desc")
    List<Object[]> categoryTotals(@Param("ownerId") Long ownerId, @Param("type") TransactionType type,
                                  @Param("start") LocalDate start, @Param("end") LocalDate end);
    @Query("select coalesce(sum(t.amount), 0) from FinancialTransaction t where t.owner.id = :ownerId and t.household is null and t.type = :type and t.transactionDate between :start and :end")
    BigDecimal sumPersonal(@Param("ownerId") Long ownerId, @Param("type") TransactionType type,
                           @Param("start") LocalDate start, @Param("end") LocalDate end);
    @Query("select t.category.name, sum(t.amount) from FinancialTransaction t where t.owner.id = :ownerId and t.household is null and t.type = :type and t.transactionDate between :start and :end group by t.category.name order by sum(t.amount) desc")
    List<Object[]> personalCategoryTotals(@Param("ownerId") Long ownerId, @Param("type") TransactionType type,
                                          @Param("start") LocalDate start, @Param("end") LocalDate end);
}
