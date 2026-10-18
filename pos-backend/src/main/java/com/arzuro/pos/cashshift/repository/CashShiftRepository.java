
package com.arzuro.pos.cashshift.repository;


import com.arzuro.pos.cashshift.entity.CashShift;
import com.arzuro.pos.common.enums.CashShiftStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CashShiftRepository extends JpaRepository<CashShift, Long> {

    boolean existsByCashier_IdAndStatus(
            Integer cashierId,
            com.arzuro.pos.common.enums.CashShiftStatus status
    );

    Optional<CashShift> findFirstByCashier_IdAndStatusOrderByOpenedAtDesc(
            Integer cashierId,
            CashShiftStatus status
    );

    List<CashShift> findAllByCashier_IdOrderByOpenedAtDesc(Integer cashierId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT cs FROM CashShift cs WHERE cs.id = :id")
    Optional<CashShift> findByIdForUpdate(@Param("id") Long id);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT cs FROM CashShift cs
    WHERE cs.cashier.id = :cashierId
      AND cs.status = :status
    ORDER BY cs.openedAt DESC
    """)
    List<CashShift> findOpenShiftsForUpdate(
            @Param("cashierId") Integer cashierId,
            @Param("status") CashShiftStatus status
    );

}
