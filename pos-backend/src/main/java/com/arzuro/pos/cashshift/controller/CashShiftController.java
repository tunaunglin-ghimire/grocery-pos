
        package com.arzuro.pos.cashshift.controller;

import com.arzuro.pos.cashshift.dto.CashMovementResponse;
import com.arzuro.pos.cashshift.dto.OpenCashShiftRequest;
import com.arzuro.pos.cashshift.dto.RecordCashMovementRequest;
import com.arzuro.pos.cashshift.entity.CashMovement;
import com.arzuro.pos.cashshift.entity.CashShift;
import com.arzuro.pos.cashshift.service.CashShiftService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.arzuro.pos.cashshift.dto.CashShiftResponse;
import com.arzuro.pos.cashshift.dto.CloseCashShiftRequest;

import java.util.List;

        @RestController
@RequestMapping("/api/cash-shifts")
public class CashShiftController {

    private final CashShiftService cashShiftService;

    public CashShiftController(CashShiftService cashShiftService) {
        this.cashShiftService = cashShiftService;
    }

    @PostMapping("/open")
    @ResponseStatus(HttpStatus.CREATED)
    public CashShiftResponse openShift(
            @Valid @RequestBody OpenCashShiftRequest request,
            Authentication authentication) {

        CashShift shift = cashShiftService.openShift(
                request,
                authentication.getName()
        );

        return CashShiftResponse.from(shift);
    }
    @PostMapping("/close")
    public CashShiftResponse closeShift(
            @Valid @RequestBody CloseCashShiftRequest request,
            Authentication authentication) {
                return CashShiftResponse.from(
                        cashShiftService.closeShift(
                                request,
                                authentication.getName()
                        )
                );
    }

    @PostMapping("/movements")
    @ResponseStatus(HttpStatus.CREATED)
    public CashMovementResponse recordMovement(
            @Valid @RequestBody RecordCashMovementRequest request,
            Authentication authentication) {

        CashMovement movement = cashShiftService.recordManualMovement(
                request,
                authentication.getName()
        );

        return CashMovementResponse.from(movement);
    }

    @GetMapping("/current")
    @PreAuthorize("hasRole('ADMIN')")
    public CashShiftResponse getCurrentShift(
            Authentication authentication) {

        return CashShiftResponse.from(
                cashShiftService.getCurrentShift(authentication.getName())
        );
    }

    @GetMapping("/{id}/movements")
    @PreAuthorize("hasRole('ADMIN')")
    public List<CashMovementResponse> getShiftMovements(
            @PathVariable Long id,
            Authentication authentication) {

        return cashShiftService
                .getShiftMovements(id, authentication.getName())
                .stream()
                .map(CashMovementResponse::from)
                .toList();
    }
}