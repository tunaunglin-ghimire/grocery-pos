package com.arzuro.pos.cashshift.service;

import com.arzuro.pos.cashshift.dto.OpenCashShiftRequest;
import com.arzuro.pos.cashshift.dto.RecordCashMovementRequest;
import com.arzuro.pos.cashshift.entity.CashMovement;
import com.arzuro.pos.cashshift.entity.CashShift;
import com.arzuro.pos.cashshift.repository.CashMovementRepository;
import com.arzuro.pos.cashshift.repository.CashShiftRepository;
import com.arzuro.pos.common.enums.CashMovementType;
import com.arzuro.pos.common.enums.CashShiftStatus;
import com.arzuro.pos.user.entity.User;
import com.arzuro.pos.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.arzuro.pos.cashshift.dto.CloseCashShiftRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class CashShiftService {

    private final CashShiftRepository cashShiftRepository;
    private final UserRepository userRepository;
    private final CashMovementRepository cashMovementRepository;

    public CashShiftService(
            CashShiftRepository cashShiftRepository,
            UserRepository userRepository,
            CashMovementRepository cashMovementRepository) {
        this.cashShiftRepository = cashShiftRepository;
        this.userRepository = userRepository;
        this.cashMovementRepository = cashMovementRepository;
    }

    @Transactional
    public CashShift openShift(
            OpenCashShiftRequest request,
            String username) {

        User cashier = userRepository.findByUserName(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("Cashier not found"));

        if (cashShiftRepository.existsByCashier_IdAndStatus(
                cashier.getId(), CashShiftStatus.OPEN)) {
            throw new IllegalStateException(
                    "You already have an open cash shift");
        }

        CashShift shift = new CashShift();
        shift.setCashier(cashier);
        shift.setStatus(CashShiftStatus.OPEN);
        shift.setOpeningCash(request.getOpeningCash());
        shift.setOpeningNote(request.getOpeningNote());
        shift.setExpectedClosingCash(request.getOpeningCash());
        shift.setActualClosingCash(BigDecimal.ZERO);
        shift.setCashDifference(BigDecimal.ZERO);

        return cashShiftRepository.save(shift);
    }

    @Transactional
    public CashMovement recordManualMovement(
            RecordCashMovementRequest request,
            String username) {

        User cashier = userRepository.findByUserName(username)
                .orElseThrow(() ->
                        new EntityNotFoundException("Cashier not found"));

        CashShift shift = cashShiftRepository
                .findFirstByCashier_IdAndStatusOrderByOpenedAtDesc(
                        cashier.getId(), CashShiftStatus.OPEN)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "You must open a cash shift first"));

        CashMovementType type = request.getMovementType();

        // These movement types must be created automatically by their
        // corresponding business operations, not entered manually.
        if (type != CashMovementType.EXPENSE
                && type != CashMovementType.OWNER_WITHDRAWAL
                && type != CashMovementType.CASH_ADDED) {
            throw new IllegalArgumentException(
                    "This movement type cannot be recorded manually");
        }

        BigDecimal amount = request.getAmount()
                .setScale(2, RoundingMode.UNNECESSARY);

        BigDecimal currentExpected = shift.getExpectedClosingCash() == null
                ? shift.getOpeningCash()
                : shift.getExpectedClosingCash();

        BigDecimal change = type == CashMovementType.CASH_ADDED
                ? amount
                : amount.negate();

        BigDecimal newExpected = currentExpected.add(change);

        if (newExpected.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Cash movement would make expected drawer cash negative");
        }

        CashMovement movement = new CashMovement();
        movement.setCashShift(shift);
        movement.setMovementType(type);
        movement.setAmount(amount);
        movement.setRecordedBy(cashier);
        movement.setNote(request.getNote());

        cashMovementRepository.save(movement);

        shift.setExpectedClosingCash(newExpected);
        cashShiftRepository.save(shift);

        return movement;
    }

    @Transactional
    public CashShift closeShift(
            CloseCashShiftRequest request,
            String username) {

        User cashier = userRepository.findByUserName(username)
                .orElseThrow(() ->
                        new EntityNotFoundException("Cashier not found"));

        CashShift shift = cashShiftRepository
                .findFirstByCashier_IdAndStatusOrderByOpenedAtDesc(
                        cashier.getId(), CashShiftStatus.OPEN)
                .orElseThrow(() ->
                        new EntityNotFoundException("No open cash shift"));

        BigDecimal actualCash = request.getActualClosingCash()
                .setScale(2, RoundingMode.UNNECESSARY);

        BigDecimal expectedCash = shift.getExpectedClosingCash() == null
                ? shift.getOpeningCash()
                : shift.getExpectedClosingCash();

        shift.setActualClosingCash(actualCash);
        shift.setCashDifference(actualCash.subtract(expectedCash));
        shift.setClosingNote(request.getClosingNote());
        shift.setClosedAt(java.time.LocalDateTime.now());
        shift.setStatus(CashShiftStatus.CLOSED);

        return cashShiftRepository.save(shift);
    }

    @Transactional(readOnly = true)
    public CashShift getCurrentShift(String username) {
        User cashier = userRepository.findByUserName(username)
                .orElseThrow(() ->
                        new EntityNotFoundException("Cashier not found"));

        return cashShiftRepository
                .findFirstByCashier_IdAndStatusOrderByOpenedAtDesc(
                        cashier.getId(), CashShiftStatus.OPEN)
                .orElseThrow(() ->
                        new EntityNotFoundException("No open cash shift"));
    }

    @Transactional(readOnly = true)
    public List<CashMovement> getShiftMovements(
            Long shiftId,
            String username) {

        User cashier = userRepository.findByUserName(username)
                .orElseThrow(() ->
                        new EntityNotFoundException("Cashier not found"));

        CashShift shift = cashShiftRepository.findById(shiftId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Cash shift not found"));

        if (!shift.getCashier().getId().equals(cashier.getId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You cannot view another cashier's shift");
        }

        return cashMovementRepository
                .findByCashShift_IdOrderByCreatedAtAsc(shiftId);
    }
}