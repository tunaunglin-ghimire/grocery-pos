package com.arzuro.pos.product.service;

import com.arzuro.pos.product.dto.ProductRequest;
import com.arzuro.pos.product.dto.ProductResponse;
import com.arzuro.pos.product.entity.Product;
import com.arzuro.pos.product.repository.ProductRepository;
import jakarta.validation.constraints.Size;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class ProductService {


    private final ProductRepository productRepository;
    public ProductService(ProductRepository productRepository){
        this.productRepository = productRepository;
    }
//    for creating product
    public ProductResponse create(ProductRequest request){
        String barcode = normalizeBarcode(request.barcode());
        if(barcode != null && productRepository.existsByBarcode(barcode)){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Barcode already exists"
            );
        }
        Product product = new Product();
        applyRequest(product, request, barcode);
        return toResponse(productRepository.save(product));
    }

//    adding bulk products
    @Transactional
    public List<ProductResponse> importProduct(
            List<ProductRequest> requests
    ){
        if(requests == null || requests.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The import file contains no product."
            );
        }
        // to detect duplicate barcodes
        Set<String> seenBarcodes = new HashSet<>();

        for(ProductRequest request: requests){
            String barcode = request.barcode();
            if(barcode != null && !barcode.isBlank()){
                String normalizeBarcode = barcode.trim();

                if(!seenBarcodes.add(normalizeBarcode)){
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Duplicate barcode in import file: "
                            + normalizeBarcode
                    );
                }
                // detect barcode that already exist in the database.
                if(productRepository.existsByBarcode(normalizeBarcode)){
                    throw  new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Barcode already exists: "+ normalizeBarcode
                    );
                }
            }
        }
        return requests.stream()
                .map(this::create)
                .toList();
    }
//    for finding all product
    @Transactional(readOnly = true)
    public List<ProductResponse> findAll(){
        return productRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }
//    for finding product by id
    @Transactional(readOnly = true)
    public ProductResponse findById(Long id){
        return toResponse(findProduct(id));
    }


//    for updating product data
    public ProductResponse update(Long id, ProductRequest request){
        Product product = findProduct(id);
        String barcode = normalizeBarcode(request.barcode());

        if(barcode != null
                && !barcode.equals(product.getBarcode())
                && productRepository.existsByBarcode(barcode)
        ){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Barcode already exists"
            );
        }
        applyRequest(product, request,barcode);

        return  toResponse(productRepository.save(product));

    }



    //    for deleting product
    public void delete(Long id){
        Product product = findProduct(id);
        productRepository.delete(product);
    }

//    function for finding product
    private Product findProduct(Long id){
        return productRepository.findById(id)
                .orElseThrow(()-> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"
                ));
    }
    // Find product by barcode
    @Transactional(readOnly = true)
    public ProductResponse findByBarcode(String barcode) {

        String normalizedBarcode = normalizeBarcode(barcode);

        if (normalizedBarcode == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Barcode is required"
            );
        }

        Product product = productRepository
                .findByBarcode(normalizedBarcode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found for barcode: " + normalizedBarcode
                ));

        return toResponse(product);
    }
//    for applying request for saving and updating
    private void applyRequest(Product product, ProductRequest request, String barcode){
        product.setName(request.name().trim());
        product.setBarcode(barcode);
        product.setCategory(normalizeText(request.category()));
        product.setCostPrice(request.costPrice());
        product.setSellingPrice(request.sellingPrice());
        product.setStockQuantity(request.stockQuantity());
        product.setImageUrl(normalizeText(request.imageUrl()));

    }

    private String normalizeBarcode(String barcode) {
        if(barcode == null || barcode.isBlank()){
            return null;
        }
        return barcode.trim();
    }

    private String normalizeText(@Size(max = 100) String value) {
        if(value == null || value.isBlank()){
            return null;
        }
        return value.trim();
    }


    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getBarcode(),
                product.getCategory(),
                product.getCostPrice(),
                product.getSellingPrice(),
                product.getStockQuantity(),
                product.getImageUrl(),
                product.getCreateAt()
        );
    }


}
