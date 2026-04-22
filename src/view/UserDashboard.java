package view;

import controller.AuthController;
import controller.CategoryController;
import controller.TransactionController;
import controller.BudgetController;
import model.Category;
import model.Transaction;
import model.Budget;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.List;

public class UserDashboard extends JFrame {
    private JTabbedPane tabbedPane;
    private JTable transactionsTable, budgetTable;
    private DefaultTableModel transactionsModel, budgetModel;
    private JLabel summaryLabel;
    private List<Category> categories;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    public UserDashboard() {
        setTitle("Smart Budget Tracker - User Dashboard");
        setSize(800, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadData();
    }

    private void initComponents() {
        tabbedPane = new JTabbedPane();

        tabbedPane.add("Transactions", createTransactionsPanel());
        tabbedPane.add("Budgets", createBudgetsPanel());
        tabbedPane.add("Summary", createSummaryPanel());

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("Welcome, " + AuthController.getCurrentUser().getUsername());
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 12));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> logout());
        topPanel.add(welcomeLabel, BorderLayout.WEST);
        topPanel.add(logoutBtn, BorderLayout.EAST);
        topPanel.add(tabbedPane, BorderLayout.CENTER);

        add(topPanel);

        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutItem = new JMenuItem("Logout");
        JMenuItem exitItem = new JMenuItem("Exit");

        logoutItem.addActionListener(e -> logout());
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(logoutItem);
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    private JPanel createTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        summaryLabel = new JLabel("My Transactions");
        summaryLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(summaryLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "Category", "Type", "Amount", "Description", "Date"};
        transactionsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        transactionsTable = new JTable(transactionsModel);
        JScrollPane scrollPane = new JScrollPane(transactionsTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Transaction");
        JButton editButton = new JButton("Edit Transaction");
        JButton deleteButton = new JButton("Delete Transaction");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> showAddTransactionDialog());
        editButton.addActionListener(e -> editTransaction());
        deleteButton.addActionListener(e -> deleteTransaction());
        refreshButton.addActionListener(e -> loadTransactions());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createBudgetsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel budgetLabel = new JLabel("Monthly Budgets");
        budgetLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(budgetLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "Category", "Budget Amount", "Month"};
        budgetModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        budgetTable = new JTable(budgetModel);
        JScrollPane scrollPane = new JScrollPane(budgetTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Budget");
        JButton editButton = new JButton("Edit Budget");
        JButton deleteButton = new JButton("Delete Budget");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> showAddBudgetDialog());
        editButton.addActionListener(e -> editBudget());
        deleteButton.addActionListener(e -> deleteBudget());
        refreshButton.addActionListener(e -> loadBudgets());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createSummaryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder());

        String currentMonth = new SimpleDateFormat("yyyy-MM").format(new java.util.Date());
        String[] summary = TransactionController.getSummary(currentMonth);

        JPanel infoPanel = new JPanel(new GridLayout(3, 2, 15, 15));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel monthLabel = new JLabel("Month: " + currentMonth);
        monthLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel incomeLabel = new JLabel("Total Income: $" + summary[0]);
        incomeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        incomeLabel.setForeground(new Color(0, 150, 0));

        JLabel expenseLabel = new JLabel("Total Expenses: $" + summary[1]);
        expenseLabel.setFont(new Font("Arial", Font.BOLD, 14));
        expenseLabel.setForeground(new Color(200, 0, 0));

        BigDecimal balance = new BigDecimal(summary[2]);
        JLabel balanceLabel = new JLabel("Balance: $" + balance);
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 16));
        balanceLabel.setForeground(balance.compareTo(BigDecimal.ZERO) >= 0 ? new Color(0, 150, 0) : new Color(200, 0, 0));

        infoPanel.add(monthLabel);
        infoPanel.add(new JLabel(""));
        infoPanel.add(incomeLabel);
        infoPanel.add(expenseLabel);
        infoPanel.add(balanceLabel);

        panel.add(infoPanel, BorderLayout.CENTER);

        return panel;
    }

    private void loadData() {
        categories = CategoryController.getAllCategories();
        loadTransactions();
        loadBudgets();
    }

    private void loadTransactions() {
        transactionsModel.setRowCount(0);
        List<Transaction> transactions = TransactionController.getUserTransactions();
        if (transactions != null) {
            for (Transaction t : transactions) {
                transactionsModel.addRow(new Object[]{
                    t.getId(),
                    t.getCategoryName(),
                    t.getType(),
                    t.getAmount(),
                    t.getDescription(),
                    t.getTransactionDate()
                });
            }
        }
    }

    private void loadBudgets() {
        budgetModel.setRowCount(0);
        List<Budget> budgets = BudgetController.getCurrentMonthBudgets();
        if (budgets != null) {
            for (Budget b : budgets) {
                budgetModel.addRow(new Object[]{
                    b.getId(),
                    b.getCategoryName(),
                    b.getAmount(),
                    b.getMonth()
                });
            }
        }
    }

    private void showAddTransactionDialog() {
        JComboBox<Category> categoryCombo = new JComboBox<>();
        for (Category c : categories) {
            categoryCombo.addItem(c);
        }

        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"INCOME", "EXPENSE"});
        JTextField amountField = new JTextField();
        JTextField descField = new JTextField();
        JTextField dateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));

        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.add(new JLabel("Category:"));
        panel.add(categoryCombo);
        panel.add(new JLabel("Type:"));
        panel.add(typeCombo);
        panel.add(new JLabel("Amount:"));
        panel.add(amountField);
        panel.add(new JLabel("Description:"));
        panel.add(descField);
        panel.add(new JLabel("Date (yyyy-MM-dd):"));
        panel.add(dateField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Transaction", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                Category selected = (Category) categoryCombo.getSelectedItem();
                if (selected == null) {
                    JOptionPane.showMessageDialog(this, "Please select a category");
                    return;
                }
                System.out.println("[VIEW] Selected category ID: " + selected.getId() + ", name: " + selected.getName());
                String type = (String) typeCombo.getSelectedItem();
                BigDecimal amount = new BigDecimal(amountField.getText().trim());
                String desc = descField.getText().trim();
                Date date = Date.valueOf(dateField.getText().trim());

                boolean success = TransactionController.addTransaction(selected.getId(), type, amount, desc, date);
                JOptionPane.showMessageDialog(this, success ? "Transaction added!" : "Failed to add transaction");
                if (success) loadTransactions();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
            }
        }
    }

    private void editTransaction() {
        int selected = transactionsTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select a transaction to edit");
            return;
        }

        int transactionId = (int) transactionsModel.getValueAt(selected, 0);
        String currentCategory = (String) transactionsModel.getValueAt(selected, 1);
        String currentType = (String) transactionsModel.getValueAt(selected, 2);
        String currentAmount = transactionsModel.getValueAt(selected, 3).toString();
        String currentDesc = (String) transactionsModel.getValueAt(selected, 4);
        String currentDate = transactionsModel.getValueAt(selected, 5).toString();

        JComboBox<Category> categoryCombo = new JComboBox<>();
        for (Category c : categories) {
            categoryCombo.addItem(c);
            if (c.getName().equals(currentCategory)) {
                categoryCombo.setSelectedItem(c);
            }
        }

        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"INCOME", "EXPENSE"});
        typeCombo.setSelectedItem(currentType);

        JTextField amountField = new JTextField(currentAmount);
        JTextField descField = new JTextField(currentDesc);
        JTextField dateField = new JTextField(currentDate);

        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.add(new JLabel("Category:"));
        panel.add(categoryCombo);
        panel.add(new JLabel("Type:"));
        panel.add(typeCombo);
        panel.add(new JLabel("Amount:"));
        panel.add(amountField);
        panel.add(new JLabel("Description:"));
        panel.add(descField);
        panel.add(new JLabel("Date (yyyy-MM-dd):"));
        panel.add(dateField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Transaction", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                Category selectedCat = (Category) categoryCombo.getSelectedItem();
                if (selectedCat == null) {
                    JOptionPane.showMessageDialog(this, "Please select a category");
                    return;
                }
                String type = (String) typeCombo.getSelectedItem();
                BigDecimal amount = new BigDecimal(amountField.getText().trim());
                String desc = descField.getText().trim();
                Date date = Date.valueOf(dateField.getText().trim());

                boolean success = TransactionController.updateTransaction(transactionId, selectedCat.getId(), type, amount, desc, date);
                JOptionPane.showMessageDialog(this, success ? "Transaction updated!" : "Failed to update transaction");
                if (success) loadTransactions();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
            }
        }
    }

    private void deleteTransaction() {
        int selected = transactionsTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select a transaction to delete");
            return;
        }

        int transactionId = (int) transactionsModel.getValueAt(selected, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this transaction?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = TransactionController.deleteTransaction(transactionId);
            JOptionPane.showMessageDialog(this, success ? "Transaction deleted!" : "Failed to delete transaction");
            if (success) loadTransactions();
        }
    }

    private void showAddBudgetDialog() {
        JComboBox<Category> categoryCombo = new JComboBox<>();
        for (Category c : categories) {
            categoryCombo.addItem(c);
        }

        JTextField amountField = new JTextField();
        String currentMonth = new SimpleDateFormat("yyyy-MM").format(new java.util.Date());
        JTextField monthField = new JTextField(currentMonth);

        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Category:"));
        panel.add(categoryCombo);
        panel.add(new JLabel("Amount:"));
        panel.add(amountField);
        panel.add(new JLabel("Month (yyyy-MM):"));
        panel.add(monthField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Budget", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                Category selected = (Category) categoryCombo.getSelectedItem();
                if (selected == null) {
                    JOptionPane.showMessageDialog(this, "Please select a category");
                    return;
                }
                BigDecimal amount = new BigDecimal(amountField.getText().trim());
                String month = monthField.getText().trim();

                boolean success = BudgetController.addBudget(selected.getId(), amount, month);
                JOptionPane.showMessageDialog(this, success ? "Budget added!" : "Failed to add budget");
                if (success) loadBudgets();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
            }
        }
    }

    private void editBudget() {
        int selected = budgetTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select a budget to edit");
            return;
        }

        int budgetId = (int) budgetModel.getValueAt(selected, 0);
        String currentAmount = budgetModel.getValueAt(selected, 2).toString();

        JTextField amountField = new JTextField(currentAmount);

        JPanel panel = new JPanel(new GridLayout(1, 2, 5, 5));
        panel.add(new JLabel("Amount:"));
        panel.add(amountField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Budget", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                BigDecimal amount = new BigDecimal(amountField.getText().trim());
                boolean success = BudgetController.updateBudget(budgetId, amount);
                JOptionPane.showMessageDialog(this, success ? "Budget updated!" : "Failed to update budget");
                if (success) loadBudgets();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
            }
        }
    }

    private void deleteBudget() {
        int selected = budgetTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select a budget to delete");
            return;
        }

        int budgetId = (int) budgetModel.getValueAt(selected, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this budget?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = BudgetController.deleteBudget(budgetId);
            JOptionPane.showMessageDialog(this, success ? "Budget deleted!" : "Failed to delete budget");
            if (success) loadBudgets();
        }
    }

    private void logout() {
        AuthController.logout();
        dispose();
        new LoginFrame().setVisible(true);
    }
}