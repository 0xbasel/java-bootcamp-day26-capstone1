package me.basel.ecommerce.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import me.basel.ecommerce.Api.ApiResponse;
import me.basel.ecommerce.Model.User;
import me.basel.ecommerce.Service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @PutMapping("/send-balance/{senderId}/{receiverId}/{amount}")
    public ResponseEntity<?> sendBalance(@PathVariable String senderId, @PathVariable String receiverId, @PathVariable double amount) {
        int status = userService.sendBalance(senderId, receiverId, amount);
        return switch (status) {
            case -5 -> ResponseEntity.status(400).body(new ApiResponse("Sender balance is less than the amount"));
            case -4 -> ResponseEntity.status(400).body(new ApiResponse("Amount must be more than 0"));
            case -3 -> ResponseEntity.status(400).body(new ApiResponse("Cannot send balance to yourself"));
            case -2 -> ResponseEntity.status(400).body(new ApiResponse("Receiver not found with that ID"));
            case -1 -> ResponseEntity.status(400).body(new ApiResponse("Sender not found with that ID"));
            default -> ResponseEntity.status(200).body(new ApiResponse("Balance sent successfully"));
        };
    }

    @PutMapping("/return/{userId}/{productId}/{merchantId}")
    public ResponseEntity<?> returnProduct(@PathVariable String userId, @PathVariable String productId, @PathVariable String merchantId) {
        int status = userService.returnProduct(userId, productId, merchantId);
        return switch (status) {
            case -3 -> ResponseEntity.status(400).body(new ApiResponse("Merchant no longer has a stock for this product"));
            case -2 -> ResponseEntity.status(400).body(new ApiResponse("User did not buy this product from this merchant"));
            case -1 -> ResponseEntity.status(400).body(new ApiResponse("User not found with that ID"));
            default -> ResponseEntity.status(200).body(new ApiResponse("Product returned successfully"));
        };
    }

    @GetMapping("/order-summary/{userId}")
    public ResponseEntity<?> getOrderSummary(@PathVariable String userId) {
        List<String> summary = userService.getOrderSummary(userId);
        if (summary == null) {
            return ResponseEntity.status(400).body(new ApiResponse("User not found with that ID"));
        }

        return ResponseEntity.status(200).body(summary);
    }

    @PutMapping("/review/{userId}/{productId}/{rating}")
    public ResponseEntity<?> reviewProduct(@PathVariable String userId, @PathVariable String productId, @PathVariable int rating) {
        int status = userService.reviewProduct(userId, productId, rating);
        return switch (status) {
            case -5 -> ResponseEntity.status(400).body(new ApiResponse("User already reviewed this product"));
            case -4 -> ResponseEntity.status(400).body(new ApiResponse("User did not buy this product"));
            case -3 -> ResponseEntity.status(400).body(new ApiResponse("Rating must be between 1 and 5"));
            case -2 -> ResponseEntity.status(400).body(new ApiResponse("Product not found with that ID"));
            case -1 -> ResponseEntity.status(400).body(new ApiResponse("User not found with that ID"));
            default -> ResponseEntity.status(200).body(new ApiResponse("Review added successfully, average rating is " + userService.getAverageRating(productId)));
        };
    }
}
