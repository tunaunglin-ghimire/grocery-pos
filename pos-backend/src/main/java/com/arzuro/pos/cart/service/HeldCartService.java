package com.arzuro.pos.cart.service;

import com.arzuro.pos.audit.service.AuditService;
import com.arzuro.pos.cart.dto.HeldCartCheckoutRequest;
import com.arzuro.pos.cart.dto.HeldCartRequest;
import com.arzuro.pos.cart.dto.HeldCartResponse;
import com.arzuro.pos.cart.entity.HeldCart;
import com.arzuro.pos.cart.repository.HeldCartRepository;
import com.arzuro.pos.customer.repository.CustomerRepository;
import com.arzuro.pos.sale.dto.SaleRequest;
import com.arzuro.pos.sale.dto.SaleResponse;
import com.arzuro.pos.sale.service.SaleService;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class HeldCartService {
    private final HeldCartRepository repository;
    private final CustomerRepository customerRepository;
    private final ObjectMapper objectMapper;
    private final SaleService saleService;
    private final AuditService auditService;

    public HeldCartService(
            HeldCartRepository repository,
            CustomerRepository customerRepository,
            ObjectMapper objectMapper,
            SaleService saleService,
            AuditService auditService
    ) {
        this.repository = repository;
        this.customerRepository = customerRepository;
        this.objectMapper = objectMapper;
        this.saleService = saleService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<HeldCartResponse> findMine(String owner) {
        return repository.findByOwnerOrderByUpdatedAtDesc(owner)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public HeldCartResponse findMineById(String owner, Long id) {
        return toResponse(getOwnedCart(owner, id));
    }

    @Transactional
    public HeldCartResponse create(String owner, HeldCartRequest request) {
        validateCartRequest(owner, request);
        if (request.customerId() != null && !customerRepository.existsById(request.customerId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + request.customerId());
        }

        HeldCart cart = new HeldCart();
        cart.setOwner(owner);
        cart.setLabel(request.label().trim());
        cart.setCustomerId(request.customerId());
        cart.setItemsJson(writeItems(request.items()));
        HeldCart saved = repository.saveAndFlush(cart);
        auditService.record(owner, "HELD_CART_SAVED", "Cart " + saved.getId(),
                "Label=" + saved.getLabel() + "; itemLines=" + request.items().size(), "cart");
        return toResponse(saved);
    }

    @Transactional
    public HeldCartResponse update(String owner, Long id, HeldCartRequest request) {
        validateCartRequest(owner, request);
        HeldCart cart = getOwnedCartForUpdate(owner, id);
        if (request.customerId() != null && !customerRepository.existsById(request.customerId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + request.customerId());
        }
        cart.setLabel(request.label().trim());
        cart.setCustomerId(request.customerId());
        cart.setItemsJson(writeItems(request.items()));
        HeldCart saved = repository.saveAndFlush(cart);
        auditService.record(owner, "HELD_CART_UPDATED", "Cart " + saved.getId(),
                "Label=" + saved.getLabel() + "; itemLines=" + request.items().size(), "cart");
        return toResponse(saved);
    }

    /**
     * Completes checkout and deletes the held cart in one database transaction.
     * If sale creation or audit logging fails, both the sale and cart deletion roll back.
     */
    @Transactional
    public SaleResponse checkout(String owner, Long id, HeldCartCheckoutRequest request) {
        if (request == null || request.paymentMethod() == null || request.discountAmount() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Payment method and discount amount are required");
        }
        HeldCart cart = getOwnedCartForUpdate(owner, id);
        List<SaleRequest.SaleLineRequest> items = readItems(cart.getItemsJson());
        SaleRequest saleRequest = new SaleRequest(
                items, request.paymentMethod(), request.discountAmount(), cart.getCustomerId(), request.cashReceived()
        );
        SaleResponse response = saleService.createSale(saleRequest, owner);
        repository.delete(cart);
        auditService.record(owner, "HELD_CART_CHECKED_OUT", "Cart " + id,
                "Receipt=" + response.receiptNumber(), "cart");
        return response;
    }

    @Transactional
    public void delete(String owner, Long id) {
        HeldCart cart = getOwnedCartForUpdate(owner, id);
        repository.delete(cart);
        auditService.record(owner, "HELD_CART_DELETED", "Cart " + id,
                "Label=" + cart.getLabel(), "cart");
    }

    private HeldCart getOwnedCart(String owner, Long id) {
        if (owner == null || owner.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user is required");
        }
        return repository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Held cart not found"));
    }

    private HeldCart getOwnedCartForUpdate(String owner, Long id) {
        if (owner == null || owner.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user is required");
        }
        return repository.findByIdAndOwnerForUpdate(id, owner)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Held cart not found"));
    }

    private void validateCartRequest(String owner, HeldCartRequest request) {
        if (owner == null || owner.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user is required");
        }
        if (request == null || request.label() == null || request.label().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart label is required");
        }
        if (request.label().trim().length() > 120) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart label must be at most 120 characters");
        }
        if (request.items() == null || request.items().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A held cart must contain at least one item");
        }
        if (request.items().size() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A held cart cannot contain more than 100 item lines");
        }
    }

    private String writeItems(List<SaleRequest.SaleLineRequest> items) {
        try {
            return objectMapper.writeValueAsString(items);
        } catch (JacksonException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not save held cart items");
        }
    }

    private List<SaleRequest.SaleLineRequest> readItems(String itemsJson) {
        try {
            List<SaleRequest.SaleLineRequest> items = objectMapper.readValue(
                    itemsJson, new TypeReference<List<SaleRequest.SaleLineRequest>>() { }
            );
            if (items == null || items.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Held cart has no items");
            }
            return items;
        } catch (JacksonException error) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Held cart data could not be read");
        }
    }

    private HeldCartResponse toResponse(HeldCart cart) {
        return new HeldCartResponse(cart.getId(), cart.getLabel(), cart.getCustomerId(),
                readItems(cart.getItemsJson()), cart.getUpdatedAt());
    }
}
