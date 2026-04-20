package controller;

import model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryController {

    public static List<Category> getAllCategories() {
        String response = AuthController.sendCommand("GET_ALL_CATEGORIES");
        if (response != null && response.startsWith("SUCCESS|CATEGORIES")) {
            return parseCategories(response);
        }
        return new ArrayList<>();
    }

    public static boolean addCategory(String name, String description) {
        String response = AuthController.sendCommand("ADD_CATEGORY|" + name + "|" + description);
        return response != null && response.startsWith("SUCCESS|ADD_CATEGORY");
    }

    public static boolean updateCategory(int id, String name, String description) {
        String response = AuthController.sendCommand("UPDATE_CATEGORY|" + id + "|" + name + "|" + description);
        return response != null && response.startsWith("SUCCESS|UPDATE_CATEGORY");
    }

    public static boolean deleteCategory(int id) {
        String response = AuthController.sendCommand("DELETE_CATEGORY|" + id);
        return response != null && response.startsWith("SUCCESS|DELETE_CATEGORY");
    }

    public static Category getCategoryById(List<Category> categories, int id) {
        for (Category category : categories) {
            if (category.getId() == id) {
                return category;
            }
        }
        return null;
    }

    private static List<Category> parseCategories(String response) {
        List<Category> categories = new ArrayList<>();
        String[] parts = response.split("\\|");
        for (int i = 2; i < parts.length; i++) {
            String[] catParts = parts[i].split(",");
            if (catParts.length >= 2) {
                Category category = new Category();
                category.setId(Integer.parseInt(catParts[0]));
                category.setName(catParts[1]);
                if (catParts.length > 2 && !catParts[2].isEmpty()) {
                    category.setDescription(catParts[2]);
                }
                categories.add(category);
            }
        }
        return categories;
    }
}
