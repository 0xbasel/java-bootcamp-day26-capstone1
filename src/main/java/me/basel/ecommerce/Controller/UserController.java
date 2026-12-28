package me.basel.ecommerce.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.basel.ecommerce.Api.ApiResponse;
import me.basel.ecommerce.Model.User;
import me.basel.ecommerce.Service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ecommerce/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/get")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.status(200).body(userService.getAllUsers());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addUser(@RequestBody @Valid User user, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(message);
        }

        boolean isAdded = userService.addUser(user);
        if (isAdded) {
            return ResponseEntity.status(200).body(new ApiResponse("User added successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("User already exists with that ID"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateUser(@PathVariable String id, @RequestBody @Valid User user, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(message);
        }

        boolean isUpdated = userService.updateUser(id, user);
        if (isUpdated) {
            return ResponseEntity.status(200).body(new ApiResponse("User updated successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("User not found with that ID"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable String id) {
        boolean isDeleted = userService.deleteUser(id);
        if (isDeleted) {
            return ResponseEntity.status(200).body(new ApiResponse("User deleted successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("User not found with that ID"));
    }

    @PutMapping("/buy/{userId}/{productId}/{merchantId}")
    public ResponseEntity<?> buyProduct(@PathVariable String userId, @PathVariable String productId, @PathVariable String merchantId) {
        int status = userService.buyProduct(userId, productId, merchantId);
        return switch (status) {
            case -5 -> ResponseEntity.status(400).body(new ApiResponse("Balance is less than the product price"));
            case -4 -> ResponseEntity.status(400).body(new ApiResponse("Merchant does not have this product in stock"));
            case -3 -> ResponseEntity.status(400).body(new ApiResponse("Merchant not found with that ID"));
            case -2 -> ResponseEntity.status(400).body(new ApiResponse("Product not found with that ID"));
            case -1 -> ResponseEntity.status(400).body(new ApiResponse("User not found with that ID"));
            default -> ResponseEntity.status(200).body(new ApiResponse("Product bought successfully"));
        };
    }

    @PutMapping("/gift-card/{senderId}/{receiverId}/{amount}")
    public ResponseEntity<?> sendGiftCard(@PathVariable String senderId, @PathVariable String receiverId, @PathVariable double amount) {
        int status = userService.sendGiftCard(senderId, receiverId, amount);
        return switch (status) {
            case -5 -> ResponseEntity.status(400).body(new ApiResponse("Sender balance is less than the gift card amount"));
            case -4 -> ResponseEntity.status(400).body(new ApiResponse("Amount must be more than 0"));
            case -3 -> ResponseEntity.status(400).body(new ApiResponse("Cannot send a gift card to yourself"));
            case -2 -> ResponseEntity.status(400).body(new ApiResponse("Receiver not found with that ID"));
            case -1 -> ResponseEntity.status(400).body(new ApiResponse("Sender not found with that ID"));
            default -> ResponseEntity.status(200).body(new ApiResponse("Gift card sent successfully"));
        };
    }

    @PutMapping("/reload/{userId}/{amount}")
    public ResponseEntity<?> reloadBalance(@PathVariable String userId, @PathVariable double amount) {
        int status = userService.reloadBalance(userId, amount);
        return switch (status) {
            case -2 -> ResponseEntity.status(400).body(new ApiResponse("Amount must be more than 0"));
            case -1 -> ResponseEntity.status(400).body(new ApiResponse("User not found with that ID"));
            case 2 -> ResponseEntity.status(200).body(new ApiResponse("Balance reloaded with a 5% bonus"));
            default -> ResponseEntity.status(200).body(new ApiResponse("Balance reloaded successfully"));
        };
    }

    @PutMapping("/refund/{userId}/{productId}/{merchantId}")
    public ResponseEntity<?> refundProduct(@PathVariable String userId, @PathVariable String productId, @PathVariable String merchantId) {
        int status = userService.refundProduct(userId, productId, merchantId);
        return switch (status) {
            case -3 -> ResponseEntity.status(400).body(new ApiResponse("Merchant no longer has a stock for this product"));
            case -2 -> ResponseEntity.status(400).body(new ApiResponse("User did not buy this product from this merchant"));
            case -1 -> ResponseEntity.status(400).body(new ApiResponse("User not found with that ID"));
            default -> ResponseEntity.status(200).body(new ApiResponse("Product refunded successfully"));
        };
    }

    @PutMapping("/exchange/{userId}/{oldProductId}/{newProductId}/{merchantId}")
    public ResponseEntity<?> exchangeProduct(@PathVariable String userId, @PathVariable String oldProductId, @PathVariable String newProductId, @PathVariable String merchantId) {
        int status = userService.exchangeProduct(userId, oldProductId, newProductId, merchantId);
        return switch (status) {
            case -7 -> ResponseEntity.status(400).body(new ApiResponse("Merchant no longer has a stock for the old product"));
            case -6 -> ResponseEntity.status(400).body(new ApiResponse("Balance is not enough to pay the difference"));
            case -5 -> ResponseEntity.status(400).body(new ApiResponse("Merchant does not have the new product in stock"));
            case -4 -> ResponseEntity.status(400).body(new ApiResponse("New product not found with that ID"));
            case -3 -> ResponseEntity.status(400).body(new ApiResponse("Choose a different product to exchange"));
            case -2 -> ResponseEntity.status(400).body(new ApiResponse("User did not buy this product from this merchant"));
            case -1 -> ResponseEntity.status(400).body(new ApiResponse("User not found with that ID"));
            default -> ResponseEntity.status(200).body(new ApiResponse("Product exchanged successfully"));
        };
    }
}
