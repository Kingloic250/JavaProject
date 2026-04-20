package database.DAO;

import database.DBConnection;
import model.Budget;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BudgetDAO {

    public boolean addBudget(Budget budget) throws SQLException {
        String sql = "INSERT INTO budgets (user_id, category_id, amount, month) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, budget.getUserId());
            if (budget.getCategoryId() != null) {
                stmt.setInt(2, budget.getCategoryId());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            stmt.setBigDecimal(3, budget.getAmount());
            stmt.setString(4, budget.getMonth());
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    budget.setId(rs.getInt(1));
                }
                return true;
            }
        }
        return false;
    }

    public boolean updateBudget(Budget budget) throws SQLException {
        String sql = "UPDATE budgets SET amount = ? WHERE id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, budget.getAmount());
            stmt.setInt(2, budget.getId());
            stmt.setInt(3, budget.getUserId());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteBudget(int id, int userId) throws SQLException {
        String sql = "DELETE FROM budgets WHERE id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    public Budget getBudgetById(int id) throws SQLException {
        String sql = "SELECT b.*, c.name as category_name FROM budgets b " +
                     "LEFT JOIN categories c ON b.category_id = c.id " +
                     "WHERE b.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return extractBudget(rs);
            }
        }
        return null;
    }

    public List<Budget> getBudgetsByUserId(int userId) throws SQLException {
        List<Budget> budgets = new ArrayList<>();
        String sql = "SELECT b.*, c.name as category_name FROM budgets b " +
                     "LEFT JOIN categories c ON b.category_id = c.id " +
                     "WHERE b.user_id = ? ORDER BY b.month DESC, c.name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                budgets.add(extractBudget(rs));
            }
        }
        return budgets;
    }

    public List<Budget> getBudgetsByMonth(int userId, String month) throws SQLException {
        List<Budget> budgets = new ArrayList<>();
        String sql = "SELECT b.*, c.name as category_name FROM budgets b " +
                     "LEFT JOIN categories c ON b.category_id = c.id " +
                     "WHERE b.user_id = ? AND b.month = ? ORDER BY c.name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, month);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                budgets.add(extractBudget(rs));
            }
        }
        return budgets;
    }

    public List<Budget> getAllBudgets() throws SQLException {
        List<Budget> budgets = new ArrayList<>();
        String sql = "SELECT b.*, c.name as category_name, u.username FROM budgets b " +
                     "LEFT JOIN categories c ON b.category_id = c.id " +
                     "LEFT JOIN users u ON b.user_id = u.id " +
                     "ORDER BY b.month DESC, u.username, c.name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                budgets.add(extractBudget(rs));
            }
        }
        return budgets;
    }

    public Budget getBudgetByCategoryAndMonth(int userId, int categoryId, String month) throws SQLException {
        String sql = "SELECT b.*, c.name as category_name FROM budgets b " +
                     "LEFT JOIN categories c ON b.category_id = c.id " +
                     "WHERE b.user_id = ? AND b.category_id = ? AND b.month = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, categoryId);
            stmt.setString(3, month);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return extractBudget(rs);
            }
        }
        return null;
    }

    private Budget extractBudget(ResultSet rs) throws SQLException {
        Budget budget = new Budget();
        budget.setId(rs.getInt("id"));
        budget.setUserId(rs.getInt("user_id"));
        int categoryId = rs.getInt("category_id");
        if (!rs.wasNull()) {
            budget.setCategoryId(categoryId);
        }
        budget.setAmount(rs.getBigDecimal("amount"));
        budget.setMonth(rs.getString("month"));
        budget.setCreatedAt(rs.getTimestamp("created_at"));
        budget.setCategoryName(rs.getString("category_name"));
        return budget;
    }
}
