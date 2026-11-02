package com.arzuro.pos.product.controller;


import com.arzuro.pos.product.dto.BulkProductImportRequest;
import com.arzuro.pos.product.dto.ProductRequest;
import com.arzuro.pos.product.dto.ProductResponse;
import com.arzuro.pos.product.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

/*
*   GET /api/products/search?q=rice&page=0&size=20
*   GET /api/products/lookup?barcode=...
*   PATCH /api/products/{id}/active
*   GET /api/products/{id}/stock-history
*   POST /api/products/{id}/price-history
* expiry/batch tracking
 */

    private final ProductService productService;
    public ProductController(ProductService productService){
        this.productService = productService;
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(
            @Valid @RequestBody ProductRequest request
            ){
        return productService.create(request);
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<ProductResponse>> importProducts(
            @Valid @RequestBody BulkProductImportRequest request
            ){
        List<ProductResponse> imported = productService.importProduct(request.products());

        return ResponseEntity.status(HttpStatus.CREATED).body(imported);
    }


    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ProductResponse> findAll(){
        return productService.findAll();
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponse findById(@PathVariable Long id){
        return productService.findById(id);
    }

    @GetMapping("/barcode/{barcode}")
    public ProductResponse getByBarcode(
            @PathVariable String barcode) {
        return productService.findByBarcode(barcode);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ProductResponse update(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request
    ){
        return productService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void delete(@PathVariable Long id){
        productService.delete(id);
    }


}
