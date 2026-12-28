package me.basel.ecommerce.Service;

import lombok.RequiredArgsConstructor;
import me.basel.ecommerce.Model.Category;
import me.basel.ecommerce.Model.Product;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final CategoryService categoryService;

    private final List<Product> products = new ArrayList<>();

    public List<Product> getAllProducts() {
        return products;
    }

    /*
    -2 => category id not found
    -1 => product already exists
    1 => product added successfully
     */
    public int addProduct(Product product) {
        if (getProductById(product.getId()) != null) {
            return -1;
        }

        Category category = categoryService.getCategoryById(product.getCategoryId());
        if (category == null) {
            return -2;
        }

        products.add(product);
        return 1;
    }

    /*
    -2 => category id not found
    -1 => product not found
    1 => product updated successfully
     */
    public int updateProduct(String id, Product product) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equals(id)) {
                if (categoryService.getCategoryById(product.getCategoryId()) == null) {
                    return -2;
                }

                product.setId(id);
                products.set(i, product);
                return 1;
            }
        }
        return -1;
    }

    public boolean deleteProduct(String id) {
        Product product = getProductById(id);
        if (product == null) {
            return false;
        }

        products.remove(product);
        return true;
    }

    public Product getProductById(String id) {
        for (Product product : products) {
            if (product.getId().equals(id)) {
                return product;
            }
        }
        return null;
    }

    /*
    -2 => quantity is not positive
    -1 => product not found
    0 => delivery is free
    more than 0 => the amount left to get free delivery
     */
    public double getAmountForFreeDelivery(String productId, int quantity) {
        Product product = getProductById(productId);
        if (product == null) {
            return -1;
        }

        if (quantity <= 0) {
            return -2;
        }

        double total = product.getPrice() * quantity;
        if (total >= 200) {
            return 0;
        }
        return 200 - total;
    }
}
