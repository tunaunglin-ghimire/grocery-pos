package com.arzuro.pos.cart.controller;

import com.arzuro.pos.cart.dto.HeldCartCheckoutRequest;
import com.arzuro.pos.cart.dto.HeldCartRequest;
import com.arzuro.pos.cart.dto.HeldCartResponse;
import com.arzuro.pos.cart.service.HeldCartService;
import com.arzuro.pos.sale.dto.SaleResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/held-carts")
@PreAuthorize("hasAnyRole('ADMIN','MANAGER','SALESMAN')")
public class HeldCartController {
    private final HeldCartService service;

    public HeldCartController(HeldCartService service) {
        this.service = service;
    }

    @GetMapping
    public List<HeldCartResponse> findMine(Authentication authentication) {
        return service.findMine(authentication.getName());
    }

    @GetMapping("/{id}")
    public HeldCartResponse findMineById(Authentication authentication, @PathVariable Long id) {
        return service.findMineById(authentication.getName(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HeldCartResponse create(Authentication authentication,
                                   @Valid @RequestBody HeldCartRequest request) {
        return service.create(authentication.getName(), request);
    }

    @PutMapping("/{id}")
    public HeldCartResponse update(Authentication authentication, @PathVariable Long id,
                                   @Valid @RequestBody HeldCartRequest request) {
        return service.update(authentication.getName(), id, request);
    }

    @PostMapping("/{id}/checkout")
    public SaleResponse checkout(Authentication authentication, @PathVariable Long id,
                                 @Valid @RequestBody HeldCartCheckoutRequest request) {
        return service.checkout(authentication.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication authentication, @PathVariable Long id) {
        service.delete(authentication.getName(), id);
    }
}
