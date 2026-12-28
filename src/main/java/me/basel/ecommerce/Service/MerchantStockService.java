package me.basel.ecommerce.Service;

import lombok.RequiredArgsConstructor;
import me.basel.ecommerce.Model.MerchantStock;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantStockService {

    private final ProductService productService;
    private final MerchantService merchantService;

    private final List<MerchantStock> merchantStocks = new ArrayList<>();

    public List<MerchantStock> getAllMerchantStocks() {
        return merchantStocks;
    }

    /*
    -4 => merchant already has a stock for this product
    -3 => product not found
    -2 => merchant not found
    -1 => merchant stock already exists
    1 => merchant stock added successfully
     */
    public int addMerchantStock(MerchantStock merchantStock) {
        if (getMerchantStockById(merchantStock.getId()) != null) {
            return -1;
        }

        if (merchantService.getMerchantById(merchantStock.getMerchantId()) == null) {
            return -2;
        }

        if (productService.getProductById(merchantStock.getProductId()) == null) {
            return -3;
        }

        if (getMerchantStock(merchantStock.getProductId(), merchantStock.getMerchantId()) != null) {
            return -4;
        }

        merchantStocks.add(merchantStock);
        return 1;
    }

    /*
    -4 => merchant already has another stock for this product
    -3 => product not found
    -2 => merchant not found
    -1 => merchant stock not found
    1 => merchant stock updated successfully
     */
    public int updateMerchantStock(String id, MerchantStock merchantStock) {
        for (int i = 0; i < merchantStocks.size(); i++) {
            if (merchantStocks.get(i).getId().equals(id)) {
                if (merchantService.getMerchantById(merchantStock.getMerchantId()) == null) {
                    return -2;
                }

                if (productService.getProductById(merchantStock.getProductId()) == null) {
                    return -3;
                }

                MerchantStock existing = getMerchantStock(merchantStock.getProductId(), merchantStock.getMerchantId());
                if (existing != null && !existing.getId().equals(id)) {
                    return -4;
                }

                merchantStock.setId(id);
                merchantStocks.set(i, merchantStock);
                return 1;
            }
        }
        return -1;
    }

    public boolean deleteMerchantStock(String id) {
        MerchantStock merchantStock = getMerchantStockById(id);
        if (merchantStock == null) {
            return false;
        }

        merchantStocks.remove(merchantStock);
        return true;
    }

    public MerchantStock getMerchantStockById(String id) {
        for (MerchantStock merchantStock : merchantStocks) {
            if (merchantStock.getId().equals(id)) {
                return merchantStock;
            }
        }
        return null;
    }

    public MerchantStock getMerchantStock(String productId, String merchantId) {
        for (MerchantStock merchantStock : merchantStocks) {
            if (merchantStock.getProductId().equals(productId) && merchantStock.getMerchantId().equals(merchantId)) {
                return merchantStock;
            }
        }
        return null;
    }

    /*
    -4 => amount is not positive
    -3 => product not found
    -2 => merchant not found
    -1 => merchant does not have a stock for this product
    1 => stock added successfully
     */
    public int addStock(String productId, String merchantId, int amount) {
        if (amount <= 0) {
            return -4;
        }

        if (productService.getProductById(productId) == null) {
            return -3;
        }

        if (merchantService.getMerchantById(merchantId) == null) {
            return -2;
        }

        MerchantStock merchantStock = getMerchantStock(productId, merchantId);
        if (merchantStock == null) {
            return -1;
        }

        merchantStock.setStock(merchantStock.getStock() + amount);
        return 1;
    }

    /*
    -7 => sender must keep at least 11 in stock
    -6 => receiver does not have a stock for this product
    -5 => sender does not have a stock for this product
    -4 => amount is not positive
    -3 => sender and receiver are the same merchant
    -2 => merchant not found
    -1 => product not found
    1 => stock transferred successfully
     */
    public int transferStock(String productId, String fromMerchantId, String toMerchantId, int amount) {
        if (productService.getProductById(productId) == null) {
            return -1;
        }

        if (merchantService.getMerchantById(fromMerchantId) == null || merchantService.getMerchantById(toMerchantId) == null) {
            return -2;
        }

        if (fromMerchantId.equals(toMerchantId)) {
            return -3;
        }

        if (amount <= 0) {
            return -4;
        }

        MerchantStock fromStock = getMerchantStock(productId, fromMerchantId);
        if (fromStock == null) {
            return -5;
        }

        MerchantStock toStock = getMerchantStock(productId, toMerchantId);
        if (toStock == null) {
            return -6;
        }

        if (fromStock.getStock() - amount < 11) {
            return -7;
        }

        fromStock.setStock(fromStock.getStock() - amount);
        toStock.setStock(toStock.getStock() + amount);
        return 1;
    }

    /*
    -1 => merchant not found
    0 => no product is low in stock
    1 or more => number of products refilled
     */
    public int refillStock(String merchantId) {
        if (merchantService.getMerchantById(merchantId) == null) {
            return -1;
        }

        int refilled = 0;
        for (MerchantStock merchantStock : merchantStocks) {
            if (merchantStock.getMerchantId().equals(merchantId) && merchantStock.getStock() < 20) {
                merchantStock.setStock(50);
                refilled++;
            }
        }
        return refilled;
    }
}
