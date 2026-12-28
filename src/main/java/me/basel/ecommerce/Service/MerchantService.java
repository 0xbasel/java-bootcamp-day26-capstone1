package me.basel.ecommerce.Service;

import me.basel.ecommerce.Model.Merchant;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MerchantService {

    private final List<Merchant> merchants = new ArrayList<>();

    public List<Merchant> getAllMerchants() {
        return merchants;
    }

    public boolean addMerchant(Merchant merchant) {
        if (getMerchantById(merchant.getId()) != null) {
            return false;
        }

        merchants.add(merchant);
        return true;
    }

    public boolean updateMerchant(String id, Merchant merchant) {
        for (int i = 0; i < merchants.size(); i++) {
            if (merchants.get(i).getId().equals(id)) {
                merchant.setId(id);
                merchants.set(i, merchant);
                return true;
            }
        }
        return false;
    }

    public boolean deleteMerchant(String id) {
        Merchant merchant = getMerchantById(id);
        if (merchant == null) {
            return false;
        }

        merchants.remove(merchant);
        return true;
    }

    public Merchant getMerchantById(String id) {
        for (Merchant merchant : merchants) {
            if (merchant.getId().equals(id)) {
                return merchant;
            }
        }
        return null;
    }
}
