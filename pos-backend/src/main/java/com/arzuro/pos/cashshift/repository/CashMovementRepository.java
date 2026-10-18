
package com.arzuro.pos.cashshift.repository;

import com.arzuro.pos.cashshift.entity.CashMovement;
import com.arzuro.pos.cashshift.entity.CashShift;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CashMovementRepository extends JpaRepository<CashMovement, Long> {

    List<CashMovement> findByCashShiftOrderByCreatedAtAsc(CashShift cashShift);

    List<CashMovement> findByCashShift_IdOrderByCreatedAtAsc(Long cashShiftId);
}
