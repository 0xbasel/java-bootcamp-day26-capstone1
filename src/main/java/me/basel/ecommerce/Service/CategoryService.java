package me.basel.ecommerce.Service;

import me.basel.ecommerce.Model.Category;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryService {

    private final List<Category> categories = new ArrayList<>();

    public List<Category> getAllCategories() {
        return categories;
    }

    public boolean addCategory(Category category) {
        if (getCategoryById(category.getId()) != null) {
            return false;
        }

        categories.add(category);
        return true;
    }

    public boolean updateCategory(String id, Category category) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId().equals(id)) {
                category.setId(id);
                categories.set(i, category);
                return true;
            }
        }
        return false;
    }

    public boolean deleteCategory(String id) {
        Category category = getCategoryById(id);
        if (category == null) {
            return false;
        }

        categories.remove(category);
        return true;
    }

    public Category getCategoryById(String id) {
        for (Category category : categories) {
            if (category.getId().equals(id)) {
                return category;
            }
        }
        return null;
    }
}
