package me.basel.ecommerce.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.basel.ecommerce.Api.ApiResponse;
import me.basel.ecommerce.Model.MerchantStock;
import me.basel.ecommerce.Service.MerchantStockService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ecommerce/merchant-stock")
@RequiredArgsConstructor
public class MerchantStockController {

    private final MerchantStockService merchantStockService;

    @GetMapping("/get")
    public ResponseEntity<?> getAllMerchantStocks() {
        return ResponseEntity.status(200).body(merchantStockService.getAllMerchantStocks());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addMerchantStock(@RequestBody @Valid MerchantStock merchantStock, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(message);
        }

        int status = merchantStockService.addMerchantStock(merchantStock);
        return switch (status) {
            case -4 -> ResponseEntity.status(400).body(new ApiResponse("Merchant already has a stock for this product"));
            case -3 -> ResponseEntity.status(400).body(new ApiResponse("Product not found with that ID"));
            case -2 -> ResponseEntity.status(400).body(new ApiResponse("Merchant not found with that ID"));
            case -1 -> ResponseEntity.status(400).body(new ApiResponse("Merchant Stock already exists with that ID"));
            default -> ResponseEntity.status(200).body(new ApiResponse("Merchant Stock added successfully"));
        };
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateMerchantStock(@PathVariable String id, @RequestBody @Valid MerchantStock merchantStock, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(message);
        }

        int status = merchantStockService.updateMerchantStock(id, merchantStock);
        return switch (status) {
            case -4 -> ResponseEntity.status(400).body(new ApiResponse("Merchant already has a stock for this product"));
            case -3 -> ResponseEntity.status(400).body(new ApiResponse("Product not found with that ID"));
            case -2 -> ResponseEntity.status(400).body(new ApiResponse("Merchant not found with that ID"));
            case -1 -> ResponseEntity.status(400).body(new ApiResponse("Merchant Stock not found with that ID"));
            default -> ResponseEntity.status(200).body(new ApiResponse("Merchant Stock updated successfully"));
        };
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteMerchantStock(@PathVariable String id) {
        boolean isDeleted = merchantStockService.deleteMerchantStock(id);
        if (isDeleted) {
            return ResponseEntity.status(200).body(new ApiResponse("Merchant Stock deleted successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Merchant Stock not found with that ID"));
    }

    @PutMapping("/add-stock/{productId}/{merchantId}/{amount}")
    public ResponseEntity<?> addStock(@PathVariable String productId, @PathVariable String merchantId, @PathVariable int amount) {
        int status = merchantStockService.addStock(productId, merchantId, amount);
        return switch (status) {
            case -4 -> ResponseEntity.status(400).body(new ApiResponse("Amount must be more than 0"));
            case -3 -> ResponseEntity.status(400).body(new ApiResponse("Product not found with that ID"));
            case -2 -> ResponseEntity.status(400).body(new ApiResponse("Merchant not found with that ID"));
            case -1 -> ResponseEntity.status(400).body(new ApiResponse("Merchant does not have a stock for this product"));
            default -> ResponseEntity.status(200).body(new ApiResponse("Stock added successfully"));
        };
    }

    @PutMapping("/transfer/{productId}/{fromMerchantId}/{toMerchantId}/{amount}")
    public ResponseEntity<?> transferStock(@PathVariable String productId, @PathVariable String fromMerchantId, @PathVariable String toMerchantId, @PathVariable int amount) {
        int status = merchantStockService.transferStock(productId, fromMerchantId, toMerchantId, amount);
        return switch (status) {
            case -7 -> ResponseEntity.status(400).body(new ApiResponse("Sender must keep at least 11 in stock"));
            case -6 -> ResponseEntity.status(400).body(new ApiResponse("Receiver does not have a stock for this product"));
            case -5 -> ResponseEntity.status(400).body(new ApiResponse("Sender does not have a stock for this product"));
            case -4 -> ResponseEntity.status(400).body(new ApiResponse("Amount must be more than 0"));
            case -3 -> ResponseEntity.status(400).body(new ApiResponse("Cannot transfer stock to the same merchant"));
            case -2 -> ResponseEntity.status(400).body(new ApiResponse("Merchant not found with that ID"));
            case -1 -> ResponseEntity.status(400).body(new ApiResponse("Product not found with that ID"));
            default -> ResponseEntity.status(200).body(new ApiResponse("Stock transferred successfully"));
        };
    }

    @PutMapping("/refill/{merchantId}")
    public ResponseEntity<?> refillStock(@PathVariable String merchantId) {
        int status = merchantStockService.refillStock(merchantId);
        return switch (status) {
            case -1 -> ResponseEntity.status(400).body(new ApiResponse("Merchant not found with that ID"));
            case 0 -> ResponseEntity.status(400).body(new ApiResponse("No products are low in stock"));
            default -> ResponseEntity.status(200).body(new ApiResponse("Products refilled: " + status));
        };
    }
}
