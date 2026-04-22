package view;

import controller.AuthController;
import controller.CategoryController;
import controller.TransactionController;
import controller.BudgetController;
import model.Category;
import model.Transaction;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JFrame {
    private JTabbedPane tabbedPane;
    private JTable usersTable, categoriesTable, transactionsTable;
    private DefaultTableModel usersModel, categoriesModel, transactionsModel;
    private JLabel summaryLabel;

    public AdminDashboard() {
        setTitle("Smart Budget Tracker - Admin Dashboard");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadData();
    }

    private void initComponents() {
        tabbedPane = new JTabbedPane();

        tabbedPane.add("Users", createUsersPanel());
        tabbedPane.add("Categories", createCategoriesPanel());
        tabbedPane.add("Transactions", createTransactionsPanel());

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("Welcome, " + AuthController.getCurrentUser().getUsername() + " (Admin)");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 12));
        welcomeLabel.setForeground(new Color(0, 100, 200));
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

    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        summaryLabel = new JLabel("Welcome, Admin!");
        summaryLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(summaryLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "Username", "Role"};
        usersModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        usersTable = new JTable(usersModel);
        JScrollPane scrollPane = new JScrollPane(usersTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add User");
        JButton editButton = new JButton("Edit User");
        JButton deleteButton = new JButton("Delete User");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> showAddUserDialog());
        editButton.addActionListener(e -> editUser());
        deleteButton.addActionListener(e -> deleteUser());
        refreshButton.addActionListener(e -> loadUsers());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCategoriesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"ID", "Name", "Description"};
        categoriesModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        categoriesTable = new JTable(categoriesModel);
        JScrollPane scrollPane = new JScrollPane(categoriesTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Category");
        JButton editButton = new JButton("Edit Category");
        JButton deleteButton = new JButton("Delete Category");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> showAddCategoryDialog());
        editButton.addActionListener(e -> editCategory());
        deleteButton.addActionListener(e -> deleteCategory());
        refreshButton.addActionListener(e -> loadCategories());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"ID", "User", "Category", "Type", "Amount", "Description", "Date"};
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
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadTransactions());
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadData() {
        loadUsers();
        loadCategories();
        loadTransactions();
    }

    private void loadUsers() {
        usersModel.setRowCount(0);
        List<User> users = AuthController.getAllUsers();
        if (users != null) {
            for (User user : users) {
                usersModel.addRow(new Object[]{user.getId(), user.getUsername(), user.getRole()});
            }
        }
    }

    private void loadCategories() {
        categoriesModel.setRowCount(0);
        List<Category> categories = CategoryController.getAllCategories();
        if (categories != null) {
            for (Category category : categories) {
                categoriesModel.addRow(new Object[]{category.getId(), category.getName(), category.getDescription()});
            }
        }
    }

    private void loadTransactions() {
        transactionsModel.setRowCount(0);
        List<Transaction> transactions = TransactionController.getAllTransactions();
        if (transactions != null) {
            for (Transaction t : transactions) {
                transactionsModel.addRow(new Object[]{
                    t.getId(),
                    t.getUsername() != null ? t.getUsername() : t.getUserId(),
                    t.getCategoryName(),
                    t.getType(),
                    t.getAmount(),
                    t.getDescription(),
                    t.getTransactionDate()
                });
            }
        }
    }

    private void showAddUserDialog() {
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"USER", "ADMIN"});

        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Role:"));
        panel.add(roleCombo);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add User", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String role = (String) roleCombo.getSelectedItem();

            if (!username.isEmpty() && !password.isEmpty()) {
                boolean success = AuthController.addUser(username, password, role);
                JOptionPane.showMessageDialog(this, success ? "User added!" : "Failed to add user");
                if (success) loadUsers();
            } else {
                JOptionPane.showMessageDialog(this, "Please fill all fields");
            }
        }
    }

    private void editUser() {
        int selected = usersTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select a user to edit");
            return;
        }

        int userId = (int) usersModel.getValueAt(selected, 0);
        String currentUsername = (String) usersModel.getValueAt(selected, 1);
        String currentRole = (String) usersModel.getValueAt(selected, 2);

        JTextField usernameField = new JTextField(currentUsername);
        JPasswordField passwordField = new JPasswordField();
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"USER", "ADMIN"});
        roleCombo.setSelectedItem(currentRole);

        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("New Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Role:"));
        panel.add(roleCombo);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit User", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String role = (String) roleCombo.getSelectedItem();

            String finalPassword = password.isEmpty() ? "user123" : password;
            boolean success = AuthController.updateUser(userId, username, finalPassword, role);
            JOptionPane.showMessageDialog(this, success ? "User updated!" : "Failed to update user");
            if (success) loadUsers();
        }
    }

    private void deleteUser() {
        int selected = usersTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select a user to delete");
            return;
        }

        int userId = (int) usersModel.getValueAt(selected, 0);
        String username = (String) usersModel.getValueAt(selected, 1);

        int confirm = JOptionPane.showConfirmDialog(this, "Delete user: " + username + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = AuthController.deleteUser(userId);
            JOptionPane.showMessageDialog(this, success ? "User deleted!" : "Failed to delete user");
            if (success) loadUsers();
        }
    }

    private void showAddCategoryDialog() {
        JTextField nameField = new JTextField();
        JTextField descField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Description:"));
        panel.add(descField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Category", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String desc = descField.getText().trim();

            if (!name.isEmpty()) {
                boolean success = CategoryController.addCategory(name, desc);
                JOptionPane.showMessageDialog(this, success ? "Category added!" : "Failed to add category");
                if (success) loadCategories();
            }
        }
    }

    private void editCategory() {
        int selected = categoriesTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select a category to edit");
            return;
        }

        int categoryId = (int) categoriesModel.getValueAt(selected, 0);
        String currentName = (String) categoriesModel.getValueAt(selected, 1);
        String currentDesc = (String) categoriesModel.getValueAt(selected, 2);

        JTextField nameField = new JTextField(currentName);
        JTextField descField = new JTextField(currentDesc);

        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Description:"));
        panel.add(descField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Category", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String desc = descField.getText().trim();

            boolean success = CategoryController.updateCategory(categoryId, name, desc);
            JOptionPane.showMessageDialog(this, success ? "Category updated!" : "Failed to update category");
            if (success) loadCategories();
        }
    }

    private void deleteCategory() {
        int selected = categoriesTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select a category to delete");
            return;
        }

        int categoryId = (int) categoriesModel.getValueAt(selected, 0);
        String name = (String) categoriesModel.getValueAt(selected, 1);

        int confirm = JOptionPane.showConfirmDialog(this, "Delete category: " + name + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = CategoryController.deleteCategory(categoryId);
            JOptionPane.showMessageDialog(this, success ? "Category deleted!" : "Failed to delete category");
            if (success) loadCategories();
        }
    }

    private void logout() {
        AuthController.logout();
        dispose();
        new LoginFrame().setVisible(true);
    }
}