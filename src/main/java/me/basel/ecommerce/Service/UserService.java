package me.basel.ecommerce.Service;

import lombok.RequiredArgsConstructor;
import me.basel.ecommerce.Model.MerchantStock;
import me.basel.ecommerce.Model.Product;
import me.basel.ecommerce.Model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final ProductService productService;
    private final MerchantService merchantService;
    private final MerchantStockService merchantStockService;

    private final List<User> users = new ArrayList<>();

    private final Map<String, List<Double>> paidPrices = new HashMap<>();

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
    1 => gift card sent successfully
     */
    public int sendGiftCard(String senderId, String receiverId, double amount) {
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
    -2 => amount is not positive
    -1 => user not found
    1 => balance reloaded successfully
    2 => balance reloaded with the bonus
     */
    public int reloadBalance(String userId, double amount) {
        User user = getUserById(userId);
        if (user == null) {
            return -1;
        }

        if (!(amount > 0)) {
            return -2;
        }

        if (amount >= 100) {
            double bonus = amount * 5 / 100;
            user.setBalance(user.getBalance() + amount + bonus);
            return 2;
        }

        user.setBalance(user.getBalance() + amount);
        return 1;
    }

    /*
    -3 => merchant no longer has a stock for this product
    -2 => user did not buy this product from this merchant
    -1 => user not found
    1 => product refunded successfully
     */
    public int refundProduct(String userId, String productId, String merchantId) {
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

    /*
    -7 => merchant no longer has a stock for the old product
    -6 => balance is not enough to pay the difference
    -5 => new product is not in the merchant's stock
    -4 => new product not found
    -3 => both products are the same
    -2 => user did not buy the old product from this merchant
    -1 => user not found
    1 => product exchanged successfully
     */
    public int exchangeProduct(String userId, String oldProductId, String newProductId, String merchantId) {
        User user = getUserById(userId);
        if (user == null) {
            return -1;
        }

        List<Double> prices = paidPrices.get(userId + "/" + oldProductId + "/" + merchantId);
        if (prices == null || prices.isEmpty()) {
            return -2;
        }

        if (oldProductId.equals(newProductId)) {
            return -3;
        }

        Product newProduct = productService.getProductById(newProductId);
        if (newProduct == null) {
            return -4;
        }

        MerchantStock newStock = merchantStockService.getMerchantStock(newProductId, merchantId);
        if (merchantService.getMerchantById(merchantId) == null || newStock == null || newStock.getStock() < 1) {
            return -5;
        }

        double paidPrice = prices.get(prices.size() - 1);
        if (user.getBalance() + paidPrice < newProduct.getPrice()) {
            return -6;
        }

        if (refundProduct(userId, oldProductId, merchantId) != 1) {
            return -7;
        }
        return buyProduct(userId, newProductId, merchantId);
    }
}
