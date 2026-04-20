package controller;

import model.Budget;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class BudgetController {

    public static List<Budget> getBudgets(String month) {
        String command = month != null ? "GET_BUDGETS|" + month : "GET_BUDGETS";
        String response = AuthController.sendCommand(command);
        if (response != null && response.startsWith("SUCCESS|BUDGETS")) {
            return parseBudgets(response);
        }
        return new ArrayList<>();
    }

    public static List<Budget> getCurrentMonthBudgets() {
        String currentMonth = new SimpleDateFormat("yyyy-MM").format(new Date());
        return getBudgets(currentMonth);
    }

    public static boolean addBudget(Integer categoryId, BigDecimal amount, String month) {
        String catId = categoryId != null ? String.valueOf(categoryId) : "";
        String response = AuthController.sendCommand("ADD_BUDGET|" + catId + "|" + amount + "|" + month);
        return response != null && response.startsWith("SUCCESS|ADD_BUDGET");
    }

    public static boolean updateBudget(int id, BigDecimal amount) {
        String response = AuthController.sendCommand("UPDATE_BUDGET|" + id + "|" + amount);
        return response != null && response.startsWith("SUCCESS|UPDATE_BUDGET");
    }

    public static boolean deleteBudget(int id) {
        String response = AuthController.sendCommand("DELETE_BUDGET|" + id);
        return response != null && response.startsWith("SUCCESS|DELETE_BUDGET");
    }

    private static List<Budget> parseBudgets(String response) {
        List<Budget> budgets = new ArrayList<>();
        String[] parts = response.split("\\|");
        for (int i = 2; i < parts.length; i++) {
            String[] budgetParts = parts[i].split(",");
            if (budgetParts.length >= 5) {
                Budget budget = new Budget();
                budget.setId(Integer.parseInt(budgetParts[0]));
                budget.setUserId(Integer.parseInt(budgetParts[1]));
                if (!budgetParts[2].isEmpty()) {
                    budget.setCategoryId(Integer.parseInt(budgetParts[2]));
                }
                budget.setAmount(new BigDecimal(budgetParts[3]));
                budget.setMonth(budgetParts[4]);
                budgets.add(budget);
            }
        }
        return budgets;
    }
}