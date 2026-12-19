package com.budget.repository;

import com.budget.entity.Category;
import com.budget.entity.TransactionType;
import com.budget.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByTransactionTypeAndOwnerIsNullOrTransactionTypeAndOwner(TransactionType globalType, TransactionType userType, User owner);
    Optional<Category> findByIdAndTransactionType(Long id, TransactionType type);
}
