package org.example.bank.repository;
import jakarta.persistence.LockModeType;
import org.example.bank.entity.Account;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.id = :id")
    Optional<Account> findByIdForUpdate(@Param("id") UUID id);
    Optional<Account> findByAccountNo(String accountNo);
    boolean existsByAccountNo(String accountNo);
}