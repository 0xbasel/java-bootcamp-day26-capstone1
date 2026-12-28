package me.basel.ecommerce.Service;

import lombok.RequiredArgsConstructor;
import me.basel.ecommerce.Model.MerchantStock;
import me.basel.ecommerce.Model.Product;
import me.basel.ecommerce.Model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final ProductService productService;
    private final MerchantService merchantService;
    private final MerchantStockService merchantStockService;

    private final List<User> users = new ArrayList<>();

    private final Map<String, List<Double>> paidPrices = new LinkedHashMap<>();

    private final Map<String, Integer> ratings = new HashMap<>();

    public List<User> getAllUsers() {
        return users;
    }

    public boolean addUser(User user) {
        if (getUserById(user.getId()) != null) {
            return false;
        }

        users.add(user);
        return true;
    }

    public boolean updateUser(String id, User user) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(id)) {
                user.setId(id);
                users.set(i, user);
                return true;
            }
        }
        return false;
    }

    public boolean deleteUser(String id) {
        User user = getUserById(id);
        if (user == null) {
            return false;
        }

        users.remove(user);
        paidPrices.keySet().removeIf(key -> key.startsWith(id + "/"));
        ratings.keySet().removeIf(key -> key.startsWith(id + "/"));
        return true;
    }

    public User getUserById(String id) {
        for (User user : users) {
            if (user.getId().equals(id)) {
                return user;
            }
        }
        return null;
    }

    /*
    -5 => balance is less than the product price
    -4 => product is not in the merchant's stock
    -3 => merchant not found
    -2 => product not found
    -1 => user not found
    1 => product bought successfully
     */
    public int buyProduct(String userId, String productId, String merchantId) {
        User user = getUserById(userId);
        if (user == null) {
            return -1;
        }

        Product product = productService.getProductById(productId);
        if (product == null) {
            return -2;
        }

        if (merchantService.getMerchantById(merchantId) == null) {
            return -3;
        }

        MerchantStock merchantStock = merchantStockService.getMerchantStock(productId, merchantId);
        if (merchantStock == null || merchantStock.getStock() < 1) {
            return -4;
        }

        if (user.getBalance() < product.getPrice()) {
            return -5;
        }

        merchantStock.setStock(merchantStock.getStock() - 1);
        user.setBalance(user.getBalance() - product.getPrice());

        String key = userId + "/" + productId + "/" + merchantId;
        if (!paidPrices.containsKey(key)) {
            paidPrices.put(key, new ArrayList<>());
        }
        paidPrices.get(key).add(product.getPrice());
        return 1;
    }

    /*
    -5 => sender balance is less than the amount
    -4 => amount is not positive
    -3 => sender and receiver are the same user
    -2 => receiver not found
    -1 => sender not found
    1 => balance sent successfully
     */
    public int sendBalance(String senderId, String receiverId, double amount) {
        User sender = getUserById(senderId);
        if (sender == null) {
            return -1;
        }

        User receiver = getUserById(receiverId);
        if (receiver == null) {
            return -2;
        }

        if (senderId.equals(receiverId)) {
            return -3;
        }

        if (!(amount > 0)) {
            return -4;
        }

        if (sender.getBalance() < amount) {
            return -5;
        }

        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);
        return 1;
    }

    /*
    -3 => merchant no longer has a stock for this product
    -2 => user did not buy this product from this merchant
    -1 => user not found
    1 => product returned successfully
     */
    public int returnProduct(String userId, String productId, String merchantId) {
        User user = getUserById(userId);
        if (user == null) {
            return -1;
        }

        List<Double> prices = paidPrices.get(userId + "/" + productId + "/" + merchantId);
        if (prices == null || prices.isEmpty()) {
            return -2;
        }

        MerchantStock merchantStock = merchantStockService.getMerchantStock(productId, merchantId);
        if (merchantStock == null) {
            return -3;
        }

        double paidPrice = prices.remove(prices.size() - 1);
        merchantStock.setStock(merchantStock.getStock() + 1);
        user.setBalance(user.getBalance() + paidPrice);
        return 1;
    }

    public List<String> getOrderSummary(String userId) {
        if (getUserById(userId) == null) {
            return null;
        }

        List<String> summary = new ArrayList<>();
        double total = 0;
        for (String key : paidPrices.keySet()) {
            List<Double> prices = paidPrices.get(key);
            if (key.startsWith(userId + "/") && !prices.isEmpty()) {
                double paid = 0;
                for (double price : prices) {
                    paid += price;
                }

                String productId = key.split("/")[1];
                Product product = productService.getProductById(productId);
                String name = product == null ? productId : product.getName();
                summary.add(name + ", quantity: " + prices.size() + ", paid: " + round(paid));
                total += paid;
            }
        }

        summary.add("Total paid: " + round(total));
        return summary;
    }

    /*
    -5 => user already reviewed this product
    -4 => user did not buy this product
    -3 => rating is not between 1 and 5
    -2 => product not found
    -1 => user not found
    1 => review added successfully
     */
    public int reviewProduct(String userId, String productId, int rating) {
        if (getUserById(userId) == null) {
            return -1;
        }

        if (productService.getProductById(productId) == null) {
            return -2;
        }

        if (rating < 1 || rating > 5) {
            return -3;
        }

        if (!hasBought(userId, productId)) {
            return -4;
        }

        String key = userId + "/" + productId;
        if (ratings.containsKey(key)) {
            return -5;
        }

        ratings.put(key, rating);
        return 1;
    }

    public double getAverageRating(String productId) {
        double sum = 0;
        int count = 0;
        for (String key : ratings.keySet()) {
            if (key.endsWith("/" + productId)) {
                sum += ratings.get(key);
                count++;
            }
        }

        if (count == 0) {
            return 0;
        }
        return round(sum / count);
    }

    /*
    -1 => merchant not found
    0 or more => the merchant's sales after the 10% store fee
     */
    public double getMerchantEarnings(String merchantId) {
        if (merchantService.getMerchantById(merchantId) == null) {
            return -1;
        }

        double sales = 0;
        for (String key : paidPrices.keySet()) {
            if (key.endsWith("/" + merchantId)) {
                for (double price : paidPrices.get(key)) {
                    sales += price;
                }
            }
        }

        double fee = sales * 10 / 100;
        return round(sales - fee);
    }

    private boolean hasBought(String userId, String productId) {
        for (String key : paidPrices.keySet()) {
            if (key.startsWith(userId + "/" + productId + "/") && !paidPrices.get(key).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private double round(double number) {
        return Math.round(number * 100) / 100.0;
    }
}
