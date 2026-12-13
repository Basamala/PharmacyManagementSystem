
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class PharmacyUI {

    // Main window
    private JFrame frame;

    // Input fields
    private JTextField nameField;
    private JTextField priceField;
    private JTextField quantityField;
    private JTextField expirationField;

    // Table
    private JTable drugTable;
    private DefaultTableModel tableModel;

    // Store drugs
    private ArrayList<Drug> drugList;

    // Colors
    private final Color BLUE = new Color(190, 220, 245);
    private final Color PINK = new Color(255, 220, 235);
    private final Color PURPLE = new Color(220, 205, 245);
    private final Color DARK_BLUE = new Color(65, 95, 135);
    private final Color BACKGROUND = new Color(245, 245, 255);

    // Constructor
    public PharmacyUI() {

        drugList = new ArrayList<>();

        frame = new JFrame("Pharmacy Management System");

        frame.setSize(850, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10, 10));
        frame.getContentPane().setBackground(BACKGROUND);

        createInterface();

        frame.setVisible(true);
    }

    // Create the complete interface
    private void createInterface() {

        // Title
        JLabel title = new JLabel(
                "PHARMACY MANAGEMENT SYSTEM",
                JLabel.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(DARK_BLUE);
        title.setOpaque(true);
        title.setBackground(PURPLE);
        title.setBorder(
                BorderFactory.createEmptyBorder(15, 5, 15, 5)
        );

        // Input panel
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        inputPanel.setBackground(BLUE);
        inputPanel.setBorder(
                BorderFactory.createTitledBorder("Drug Information")
        );

        nameField = new JTextField();
        priceField = new JTextField();
        quantityField = new JTextField();
        expirationField = new JTextField();

        inputPanel.add(new JLabel("Drug Name:"));
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Price:"));
        inputPanel.add(priceField);

        inputPanel.add(new JLabel("Quantity:"));
        inputPanel.add(quantityField);

        inputPanel.add(new JLabel("Expiration Date:"));
        inputPanel.add(expirationField);

        // Buttons
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton searchButton = new JButton("Search");
        JButton sellButton = new JButton("Sell");
        JButton clearButton = new JButton("Clear");

        JButton[] buttons = {
                addButton,
                updateButton,
                deleteButton,
                searchButton,
                sellButton,
                clearButton
        };

        for (JButton button : buttons) {

            button.setBackground(PINK);
            button.setForeground(DARK_BLUE);
            button.setFont(new Font("Arial", Font.BOLD, 13));
            button.setFocusPainted(false);
        }

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());

        buttonPanel.setBackground(PURPLE);

        for (JButton button : buttons) {
            buttonPanel.add(button);
        }

        // Top panel containing title, inputs and buttons
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));

        topPanel.setBackground(BACKGROUND);

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        frame.add(topPanel, BorderLayout.NORTH);

        // Table columns
        String[] columns = {
                "Name",
                "Price",
                "Quantity",
                "Expiration Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        drugTable = new JTable(tableModel);

        drugTable.setRowHeight(25);
        drugTable.setFont(new Font("Arial", Font.PLAIN, 13));
        drugTable.setSelectionBackground(PINK);
        drugTable.setSelectionForeground(Color.BLACK);

        JScrollPane scrollPane = new JScrollPane(drugTable);

        scrollPane.setBorder(
                BorderFactory.createTitledBorder("Available Drugs")
        );

        // Table occupies the center of the window
        frame.add(scrollPane, BorderLayout.CENTER);

        // Button actions
        addButton.addActionListener(e -> addDrug());

        updateButton.addActionListener(e -> updateDrug());

        deleteButton.addActionListener(e -> deleteDrug());

        searchButton.addActionListener(e -> searchDrug());

        sellButton.addActionListener(e -> sellDrug());

        clearButton.addActionListener(e -> clearFields());

        // Select a row to display its information
        drugTable.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                int row = drugTable.getSelectedRow();

                if (row != -1) {

                    nameField.setText(
                            tableModel.getValueAt(row, 0).toString()
                    );

                    priceField.setText(
                            tableModel.getValueAt(row, 1).toString()
                    );

                    quantityField.setText(
                            tableModel.getValueAt(row, 2).toString()
                    );

                    expirationField.setText(
                            tableModel.getValueAt(row, 3).toString()
                    );
                }
            }
        });
    }

    // Read and validate input
    private Drug getInputDrug() {

        try {

            String name = nameField.getText().trim();
            String priceText = priceField.getText().trim();
            String quantityText = quantityField.getText().trim();
            String expiration = expirationField.getText().trim();

            if (name.isEmpty() || priceText.isEmpty()
                    || quantityText.isEmpty() || expiration.isEmpty()) {

                JOptionPane.showMessageDialog(
                        frame,
                        "Please fill in all fields."
                );

                return null;
            }

            double price = Double.parseDouble(priceText);
            int quantity = Integer.parseInt(quantityText);

            if (price <= 0 || quantity < 0) {

                JOptionPane.showMessageDialog(
                        frame,
                        "Price must be positive and quantity cannot be negative."
                );

                return null;
            }

            return new Drug(name, price, quantity, expiration);

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    frame,
                    "Price and quantity must be valid numbers."
            );

            return null;
        }
    }

    // Add a new drug
    private void addDrug() {

        Drug drug = getInputDrug();

        if (drug == null) {
            return;
        }

        drugList.add(drug);

        refreshTable();

        clearFields();

        JOptionPane.showMessageDialog(
                frame,
                "Drug added successfully!"
        );
    }

    // Update selected drug
    private void updateDrug() {

        int row = drugTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    frame,
                    "Please select a drug to update."
            );

            return;
        }

        Drug updatedDrug = getInputDrug();

        if (updatedDrug == null) {
            return;
        }

        Drug drug = drugList.get(row);

        drug.setName(updatedDrug.getName());
        drug.setPrice(updatedDrug.getPrice());
        drug.setQuantity(updatedDrug.getQuantity());
        drug.setExpirationDate(updatedDrug.getExpirationDate());

        refreshTable();

        clearFields();

        JOptionPane.showMessageDialog(
                frame,
                "Drug updated successfully!"
        );
    }

    // Delete selected drug
    private void deleteDrug() {

        int row = drugTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    frame,
                    "Please select a drug to delete."
            );

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                frame,
                "Are you sure you want to delete this drug?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            drugList.remove(row);

            refreshTable();

            clearFields();

            JOptionPane.showMessageDialog(
                    frame,
                    "Drug deleted successfully!"
            );
        }
    }

    // Search for a drug by name
    private void searchDrug() {

        String searchName = nameField.getText().trim();

        if (searchName.isEmpty()) {

            JOptionPane.showMessageDialog(
                    frame,
                    "Please enter a drug name to search."
            );

            return;
        }

        for (int i = 0; i < drugList.size(); i++) {

            if (drugList.get(i).getName()
                    .equalsIgnoreCase(searchName)) {

                drugTable.setRowSelectionInterval(i, i);

                drugTable.scrollRectToVisible(
                        drugTable.getCellRect(i, 0, true)
                );

                JOptionPane.showMessageDialog(
                        frame,
                        "Drug found!"
                );

                return;
            }
        }

        JOptionPane.showMessageDialog(
                frame,
                "Drug not found."
        );
    }

    // Sell one unit of a drug
    private void sellDrug() {

        int row = drugTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    frame,
                    "Please select a drug to sell."
            );

            return;
        }

        Drug drug = drugList.get(row);

        if (drug.getQuantity() <= 0) {

            JOptionPane.showMessageDialog(
                    frame,
                    "This drug is out of stock!"
            );

            return;
        }

        drug.setQuantity(drug.getQuantity() - 1);

        double totalPrice = drug.getPrice();

        refreshTable();

        clearFields();

        JOptionPane.showMessageDialog(
                frame,
                "Sale completed successfully!\n"
                + "Drug: " + drug.getName()
                + "\nTotal Price: " + totalPrice
                + "\nRemaining Quantity: " + drug.getQuantity()
        );
    }

    // Update the table
    private void refreshTable() {

        tableModel.setRowCount(0);

        for (Drug drug : drugList) {

            Object[] row = {
                    drug.getName(),
                    drug.getPrice(),
                    drug.getQuantity(),
                    drug.getExpirationDate()
            };

            tableModel.addRow(row);
        }
    }

    // Clear input fields
    private void clearFields() {

        nameField.setText("");
        priceField.setText("");
        quantityField.setText("");
        expirationField.setText("");

        drugTable.clearSelection();
    }
}
