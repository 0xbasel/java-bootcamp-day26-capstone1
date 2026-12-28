package me.basel.ecommerce.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.basel.ecommerce.Api.ApiResponse;
import me.basel.ecommerce.Model.Product;
import me.basel.ecommerce.Service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ecommerce/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/get")
    public ResponseEntity<?> getAllProducts() {
        return ResponseEntity.status(200).body(productService.getAllProducts());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addProduct(@RequestBody @Valid Product product, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(message);
        }

        int status = productService.addProduct(product);
        return switch (status) {
            case -2 -> ResponseEntity.status(400).body(new ApiResponse("Category not found with that ID"));
            case -1 -> ResponseEntity.status(400).body(new ApiResponse("Product already exists with that ID"));
            default -> ResponseEntity.status(200).body(new ApiResponse("Product added successfully"));
        };
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable String id, @RequestBody @Valid Product product, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(message);
        }

        int status = productService.updateProduct(id, product);
        return switch (status) {
            case -2 -> ResponseEntity.status(400).body(new ApiResponse("Category not found with that ID"));
            case -1 -> ResponseEntity.status(400).body(new ApiResponse("Product not found with that ID"));
            default -> ResponseEntity.status(200).body(new ApiResponse("Product updated successfully"));
        };
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable String id) {
        boolean isDeleted = productService.deleteProduct(id);
        if (isDeleted) {
            return ResponseEntity.status(200).body(new ApiResponse("Product deleted successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Product not found with that ID"));
    }

    @GetMapping("/delivery/{productId}/{quantity}")
    public ResponseEntity<?> getDeliveryFee(@PathVariable String productId, @PathVariable int quantity) {
        double amountLeft = productService.getAmountForFreeDelivery(productId, quantity);
        if (amountLeft == -1) {
            return ResponseEntity.status(400).body(new ApiResponse("Product not found with that ID"));
        }
        if (amountLeft == -2) {
            return ResponseEntity.status(400).body(new ApiResponse("Quantity must be more than 0"));
        }
        if (amountLeft == 0) {
            return ResponseEntity.status(200).body(new ApiResponse("Delivery is free"));
        }

        return ResponseEntity.status(200).body(new ApiResponse("Delivery fee is 25, add " + amountLeft + " more to get free delivery"));
    }
}
