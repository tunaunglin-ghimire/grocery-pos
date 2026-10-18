
package com.arzuro.pos.serviceledger.repository;

import com.arzuro.pos.common.enums.ServiceTransactionStatus;
import com.arzuro.pos.serviceledger.entity.ServiceTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceTransactionRepository extends JpaRepository<ServiceTransaction, Long> {

    List<ServiceTransaction> findByStatusOrderByCreatedAtDesc(
            ServiceTransactionStatus status
    );

    List<ServiceTransaction> findAllByOrderByCreatedAtDesc();
    List<ServiceTransaction> findByCashShift_IdOrderByCreatedAtDesc(
            Long cashShiftId
    );
}
