package com.budget.repository;
import com.budget.entity.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.Optional;
public interface HouseholdMemberRepository extends JpaRepository<HouseholdMember,Long>{ List<HouseholdMember> findAllByHousehold(Household household); List<HouseholdMember> findAllByUser(User user); Optional<HouseholdMember> findByHouseholdAndUser(Household household,User user); Optional<HouseholdMember> findByIdAndHousehold(Long id,Household household); boolean existsByHouseholdAndUser(Household household,User user); }
