
package com.arzuro.pos.serviceledger.repository;

import com.arzuro.pos.common.enums.ServiceBalanceType;
import com.arzuro.pos.serviceledger.entity.ServiceAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ServiceAccountRepository extends JpaRepository<ServiceAccount, Long> {

    Optional<ServiceAccount> findByBalanceType(ServiceBalanceType balanceType);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT sa FROM ServiceAccount sa
        WHERE sa.balanceType = :balanceType
        """)
    Optional<ServiceAccount> findByBalanceTypeForUpdate(
            @Param("balanceType") ServiceBalanceType balanceType
    );
}
