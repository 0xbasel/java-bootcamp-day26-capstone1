package me.basel.ecommerce.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.basel.ecommerce.Api.ApiResponse;
import me.basel.ecommerce.Model.Merchant;
import me.basel.ecommerce.Service.MerchantService;
import me.basel.ecommerce.Service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ecommerce/merchant")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;
    private final UserService userService;

    @GetMapping("/get")
    public ResponseEntity<?> getAllMerchants() {
        return ResponseEntity.status(200).body(merchantService.getAllMerchants());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addMerchant(@RequestBody @Valid Merchant merchant, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(message);
        }

        boolean isAdded = merchantService.addMerchant(merchant);
        if (isAdded) {
            return ResponseEntity.status(200).body(new ApiResponse("Merchant added successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Merchant already exists with that ID"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateMerchant(@PathVariable String id, @RequestBody @Valid Merchant merchant, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(message);
        }

        boolean isUpdated = merchantService.updateMerchant(id, merchant);
        if (isUpdated) {
            return ResponseEntity.status(200).body(new ApiResponse("Merchant updated successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Merchant not found with that ID"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteMerchant(@PathVariable String id) {
        boolean isDeleted = merchantService.deleteMerchant(id);
        if (isDeleted) {
            return ResponseEntity.status(200).body(new ApiResponse("Merchant deleted successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Merchant not found with that ID"));
    }

    @GetMapping("/earnings/{merchantId}")
    public ResponseEntity<?> getMerchantEarnings(@PathVariable String merchantId) {
        double earnings = userService.getMerchantEarnings(merchantId);
        if (earnings == -1) {
            return ResponseEntity.status(400).body(new ApiResponse("Merchant not found with that ID"));
        }

        return ResponseEntity.status(200).body(new ApiResponse("Merchant earned " + earnings + " after the 10% store fee"));
    }
}
