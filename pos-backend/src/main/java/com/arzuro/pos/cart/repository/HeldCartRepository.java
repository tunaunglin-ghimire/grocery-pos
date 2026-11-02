package com.arzuro.pos.cart.repository;

import com.arzuro.pos.cart.entity.HeldCart;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface HeldCartRepository extends JpaRepository<HeldCart, Long> {
    List<HeldCart> findByOwnerOrderByUpdatedAtDesc(String owner);
    Optional<HeldCart> findByIdAndOwner(Long id, String owner);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM HeldCart c WHERE c.id = :id AND c.owner = :owner")
    Optional<HeldCart> findByIdAndOwnerForUpdate(@Param("id") Long id, @Param("owner") String owner);
}
