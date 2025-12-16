package ElectricalBillingSystem2;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.event.TableModelEvent;

import java.util.List;


public class Dashboard extends JFrame {
	
	private static final double RATE_PER_UNIT = 8.50;
    private static final double FIXED_CHARGE = 50.00;

    private JTabbedPane tabbedPane;
    
    // Summary widgets
    private JLabel totalCustomersLabel;
    private JLabel unpaidAccountsLabel;
    
    // Billing form
    private JTextField customerNameField;
    private JTextField addressField;
    private JTextField phoneField;
    private JTextField previousReadingField;
    private JTextField currentReadingField;
    private JLabel unitsTextLabel;
    private String currentReceiptText = "";

    // Customer ID display
    private JLabel customerIdTextLabel;
    private JLabel customerIdValueLabel;

    // Bill receipt
    private JTextArea displayArea;

    // Buttons
    private JButton logoutButton;
    private JButton deletePaymentBtn;
    
    // Customer Tab
    private JTable customerTable;
    private DefaultTableModel tableModel;
    private JTextField customerSearchField;
   
    // Payments Tab
    private JTable paymentTable;
    private DefaultTableModel paymentTableModel;
    private JCheckBox unpaidOnlyCheck;
    private JTextField paymentSearchField;
   
    private JLabel totalBillsLabel;
    private JLabel unpaidTotalLabel;
    private JLabel paidTotalLabel;
    


    public Dashboard() {
        setTitle("Electrical Billing System - Dashboard");
        setSize(1100, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setLayout(null);

        JLabel titleLabel = new JLabel("Admin Dashboard");
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setBounds(392, 20, 300, 35);
        getContentPane().add(titleLabel);

        tabbedPane = new JTabbedPane();
        tabbedPane.setBounds(0, 80, 1084, 780);
        getContentPane().add(tabbedPane);

        tabbedPane.addTab("Dashboard", createBillingTab());
        tabbedPane.addTab("Customers", manageCustomersTab());
        tabbedPane.addTab("Payments", managePaymentsTab());     
        
        tabbedPane.addChangeListener(e -> {
            String title = tabbedPane.getTitleAt(tabbedPane.getSelectedIndex());
            if ("Dashboard".equals(title)) loadSummaryWidgets();
            else if ("Customers".equals(title)) loadCustomerData();
            else if ("Payments".equals(title)) loadPayments();
        });
                
        loadSummaryWidgets();

    }

    /* ================= DASHBOARD/BILLING TAB ================= */

    private JPanel createBillingTab() {
        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);
        
        // ===== SUMMARY WIDGETS =====
        totalCustomersLabel = new JLabel("Total Customers: 0");
        totalCustomersLabel.setBounds(39, 19, 250, 30);
        totalCustomersLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(totalCustomersLabel);
        
        unpaidAccountsLabel = new JLabel("Unpaid Accounts: 0");
        unpaidAccountsLabel.setBounds(211, 19, 250, 30);
        unpaidAccountsLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(unpaidAccountsLabel);
        
        JSeparator separator = new JSeparator();
        separator.setBounds(39, 60, 1000, 2);
        panel.add(separator);
        
        JPanel billingFormPanel = new JPanel(null);
        billingFormPanel.setBounds(39, 80, 1000, 220);
        billingFormPanel.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Billing / Customer Input"
            )
        );
        panel.add(billingFormPanel);
                
        JLabel nameLabel = new JLabel("Customer Name:");
        nameLabel.setBounds(30, 39, 120, 25);
        billingFormPanel.add(nameLabel);
        customerNameField = new JTextField();
        customerNameField.setBounds(140, 39, 200, 25);      
        billingFormPanel.add(customerNameField);
        
     // Address
        JLabel addressLabel = new JLabel("Address:");
        addressLabel.setBounds(30, 70, 120, 25);
        billingFormPanel.add(addressLabel);

        addressField = new JTextField();
        addressField.setBounds(140, 70, 200, 25);
        billingFormPanel.add(addressField);

        // Phone Number
        JLabel phoneLabel = new JLabel("Phone Number:");
        phoneLabel.setBounds(30, 100, 120, 25);
        billingFormPanel.add(phoneLabel);

        phoneField = new JTextField();
        phoneField.setBounds(140, 100, 200, 25);
        billingFormPanel.add(phoneField);
        
        JLabel prevLabel = new JLabel("Previous Reading:");
        prevLabel.setBounds(362, 39, 120, 25);
        billingFormPanel.add(prevLabel);
        previousReadingField = new JTextField();
        previousReadingField.setBounds(472, 39, 200, 25);
        billingFormPanel.add(previousReadingField);
        
        JLabel currLabel = new JLabel("Current Reading:");
        currLabel.setBounds(362, 69, 100, 25);
        billingFormPanel.add(currLabel);
        currentReadingField = new JTextField();
        currentReadingField.setBounds(472, 69, 200, 25);
        billingFormPanel.add(currentReadingField);        
        
        JLabel unitsLabel = new JLabel("Units Consumed:");
        unitsLabel.setBounds(362, 100, 120, 25);
        billingFormPanel.add(unitsLabel);
                      
        unitsTextLabel = new JLabel("---");
        unitsTextLabel.setBounds(472, 100, 200, 25);
        unitsTextLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        unitsTextLabel.setForeground(Color.BLACK);
        billingFormPanel.add(unitsTextLabel);
        
        customerIdTextLabel = new JLabel("Customer ID:");
        customerIdTextLabel.setBounds(30, 143, 120, 25);
        customerIdTextLabel.setFont(new Font("Arial", Font.BOLD, 12));
        billingFormPanel.add(customerIdTextLabel);

        customerIdValueLabel = new JLabel("---");
        customerIdValueLabel.setBounds(130, 142, 200, 25);
        customerIdValueLabel.setFont(new Font("Arial", Font.BOLD, 14));
        customerIdValueLabel.setForeground(new Color(0, 123, 255));
        billingFormPanel.add(customerIdValueLabel);
        
        JButton calcBtn = new JButton("Calculate Bill");
        calcBtn.setBounds(729, 39, 204, 40);
        billingFormPanel.add(calcBtn);
        calcBtn.addActionListener(e -> calculateBill());
        
        JButton clearBtn = new JButton("Clear");
        clearBtn.setBounds(729, 84, 100, 30);
        billingFormPanel.add(clearBtn);
        clearBtn.addActionListener(e -> clearFields());
        
        JButton printBtn = new JButton("Print");
        printBtn.setBounds(833, 84, 100, 30);
        billingFormPanel.add(printBtn);
        printBtn.addActionListener(e -> printToFile());
 
        displayArea = new JTextArea();
        displayArea.setWrapStyleWord(true);
        displayArea.setEditable(false);
        JScrollPane receiptScroll = new JScrollPane(displayArea);
        receiptScroll.setBounds(10, 25, 980, 320);
   
        JPanel receiptPanel = new JPanel(null);
        receiptPanel.setBounds(39, 320, 1000, 360);
        receiptPanel.setBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Generated Bill"
            )
        );
        panel.add(receiptPanel);
        receiptPanel.add(receiptScroll);
        
        logoutButton = new JButton("Logout");
        logoutButton.setBounds(939, 21, 100, 30);
        logoutButton.setFocusPainted(false);
        panel.add(logoutButton);
        logoutButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                new LoginPage().setVisible(true);
                dispose();
            }
        });

        return panel;
    }

    /* ================= CUSTOMERS TAB ================= */

    private JPanel manageCustomersTab() {
        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);
        
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setBounds(39, 11, 60, 25);
        panel.add(searchLabel);

        customerSearchField = new JTextField();
        customerSearchField.setBounds(99, 11, 250, 25);
        panel.add(customerSearchField);
      
        JComboBox<String> sortCombo = new JComboBox<>(
                new String[]{"Sort by Customer ID", "Sort by Latest Added"}
        );
        sortCombo.setBounds(380, 11, 220, 25);
        panel.add(sortCombo);        

        String[] columns = {
        	    "Customer ID",        // 0
        	    "Name",               // 1
        	    "Address",            // 2
        	    "Phone",              // 3
        	    "Previous Reading",   // 4
        	    "Current Reading",    // 5
        	    "Units",              // 6
        	    "Total Bill",         // 7
        	    "Status",             // 8
        	    "Date"                // 9 (hidden)
        	};
        tableModel = new DefaultTableModel(columns, 0) {

        	@Override
        	public boolean isCellEditable(int row, int col) {

        	    String status = getValueAt(row, 8).toString(); // Status column

        	    if ("PAID".equals(status)) {
        	        return false;
        	    }

        	    // Editable columns:
        	    // Name, Address, Phone, Previous Reading, Current Reading
        	    return col == 1 || col == 2 || col == 3 || col == 4 || col == 5;
        	}
        };
        customerTable = new JTable(tableModel);       
        customerTable.getColumnModel().getColumn(9).setMinWidth(0);
        customerTable.getColumnModel().getColumn(9).setMaxWidth(0);
        customerTable.getColumnModel().getColumn(9).setWidth(0);
       
        TableRowSorter<DefaultTableModel> customerSorter =
                new TableRowSorter<>(tableModel);
        customerTable.setRowSorter(customerSorter);
        sortCombo.addActionListener(e -> {
            if (sortCombo.getSelectedIndex() == 0) {
                // Sort by Customer ID
                customerSorter.setSortKeys(
                    List.of(new RowSorter.SortKey(0, SortOrder.ASCENDING))
                );
            } else {
                // Sort by Latest Added (bill_date)
                customerSorter.setSortKeys(
                    List.of(new RowSorter.SortKey(7, SortOrder.DESCENDING))
                );
            }
        });        
      
        customerTable.getModel().addTableModelListener(e -> {

            if (e.getType() != TableModelEvent.UPDATE) return;

            int modelRow = e.getFirstRow();

            // Guard: row may no longer be visible due to filtering
            if (modelRow < 0 || modelRow >= tableModel.getRowCount()) {
                return;
            }

            saveCustomerEdit(modelRow);
        });
        
        customerSearchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {

            private void filter() {
                String text = customerSearchField.getText().trim();

                if (text.isEmpty()) {
                    customerSorter.setRowFilter(null);
                } else {
                    customerSorter.setRowFilter(
                        RowFilter.regexFilter("(?i)" + text)
                    );
                }
            }

            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        });
        
        JScrollPane scrollPane = new JScrollPane(customerTable);
        scrollPane.setBounds(39, 47, 1000, 600);
        panel.add(scrollPane);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setBounds(39, 668, 120, 35);
        panel.add(refreshBtn);
        refreshBtn.addActionListener(e -> loadCustomerData());
       
        JButton deleteBtn = new JButton("Delete Record");
        deleteBtn.setBounds(179, 668, 150, 35);
        panel.add(deleteBtn);

        deleteBtn.addActionListener(e -> deleteCustomer());

        return panel;
    }
    
    /* ================= PAYMENTS TAB ================= */
    
    private JPanel managePaymentsTab() {
        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);
        
        totalBillsLabel = new JLabel("Total Bills: 0");
        totalBillsLabel.setBounds(626, 11, 97, 25);
        panel.add(totalBillsLabel);

        unpaidTotalLabel = new JLabel("UNPAID: ₱0.00");
        unpaidTotalLabel.setBounds(728, 11, 150, 25);
        panel.add(unpaidTotalLabel);

        paidTotalLabel = new JLabel("PAID: ₱0.00");
        paidTotalLabel.setBounds(888, 11, 150, 25);
        panel.add(paidTotalLabel);
        
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setBounds(39, 11, 60, 25);
        panel.add(searchLabel);

        paymentSearchField = new JTextField();
        paymentSearchField.setBounds(99, 11, 250, 25);
        panel.add(paymentSearchField);
                
        JComboBox<String> paymentSortCombo = new JComboBox<>(
                new String[]{"Sort by Customer ID", "Sort by Latest Bill"}
        );
        paymentSortCombo.setBounds(372, 11, 220, 25);
        panel.add(paymentSortCombo);

        String[] cols = {
            "Customer ID", "Name", "Units", "Total Bill", "Status", "Bill Date", "Payment Date"
        };

        paymentTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        paymentTable = new JTable(paymentTableModel);
        paymentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        TableRowSorter<DefaultTableModel> paymentSorter =
                new TableRowSorter<>(paymentTableModel);
        paymentTable.setRowSorter(paymentSorter);

        paymentSortCombo.addActionListener(e -> {
            if (paymentSortCombo.getSelectedIndex() == 0) {
                paymentSorter.setSortKeys(
                    List.of(new RowSorter.SortKey(0, SortOrder.ASCENDING))
                );
            } else {
                paymentSorter.setSortKeys(
                    List.of(new RowSorter.SortKey(5, SortOrder.DESCENDING))
                );
            }
        });
        
        paymentSearchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {

            private void filter() {
                String text = paymentSearchField.getText().trim();

                if (text.isEmpty()) {
                    paymentSorter.setRowFilter(null);
                } else {
                    paymentSorter.setRowFilter(
                        RowFilter.regexFilter("(?i)" + text)
                    );
                }
            }

            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        });

        JScrollPane scroll = new JScrollPane(paymentTable);
        scroll.setBounds(39, 47, 1000, 596);
        panel.add(scroll);
        
        JButton markPaidBtn = new JButton("Mark as Paid");
        markPaidBtn.setBounds(179, 668, 150, 35);
        panel.add(markPaidBtn);      
        markPaidBtn.addActionListener(e -> markAsPaid());
        
        deletePaymentBtn = new JButton("Delete Bill");
        deletePaymentBtn.setBounds(39, 668, 120, 35);
        deletePaymentBtn.setEnabled(false); // 🔒 disabled by default
        panel.add(deletePaymentBtn);

        deletePaymentBtn.addActionListener(e -> deletePayment());
        paymentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                deletePaymentBtn.setEnabled(
                    paymentTable.getSelectedRow() != -1
                );
            }
        });
        
        unpaidOnlyCheck = new JCheckBox("Show UNPAID only");
        unpaidOnlyCheck.setBounds(359, 673, 200, 25);
        panel.add(unpaidOnlyCheck);
        unpaidOnlyCheck.addActionListener(e -> loadPayments());

        return panel;
    }
    
    /* ================= LOGIC METHODS ================= */
    /* ================= Billing ================= */
    private void calculateBill() {

        String customerName = customerNameField.getText().trim();
        String address = addressField.getText().trim();
        String phone = phoneField.getText().trim();

        if (customerName.isEmpty()
                || previousReadingField.getText().trim().isEmpty()
                || currentReadingField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!");
            return;
        }
        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Address is required!");
            return;
        }
        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Phone number is required!");
            return;
        }
        // Phone validation: digits only, 10–11 digits
        if (!phone.matches("\\d{10,11}")) {
            JOptionPane.showMessageDialog(
                this,
                "Phone number must be 10–11 digits and contain numbers only."
            );
            return;
        }

        int previous, current;

        try {
            previous = Integer.parseInt(previousReadingField.getText().trim());
            current = Integer.parseInt(currentReadingField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Meter readings must be numbers!");
            return;
        }

        if (current < previous) {
            JOptionPane.showMessageDialog(this, "Current reading cannot be less than previous!");
            return;
        }

        // Units computed from readings
        int units = current - previous;
        unitsTextLabel.setText(String.valueOf(units));

        // Total bill computed once
        double totalBill = FIXED_CHARGE + (units * RATE_PER_UNIT);

        try {
            Connection conn = DatabaseConnection.getConnection();
            String customerId = generateCustomerId(conn);

            String sql = """
            	    INSERT INTO customers
            	    (customer_id, customer_name, address, phone_number,
            	     previous_reading, current_reading,
            	     units_consumed, total_bill)
            	    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            	""";

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, customerId);
            pst.setString(2, customerName);
            pst.setString(3, address);
            pst.setString(4, phone);
            pst.setInt(5, previous);
            pst.setInt(6, current);
            pst.setInt(7, units);
            pst.setDouble(8, totalBill);
            pst.executeUpdate();

            customerIdValueLabel.setText(customerId);
            displayBill(customerId, previous, current, units, totalBill);

            pst.close();
            conn.close();

            loadSummaryWidgets();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    
    
    private void displayBill(String customerId, int previousReading, int currentReading, int units, double totalBill) {
    	String address = addressField.getText().trim();
    	String phone = phoneField.getText().trim();

    	double energyCharge = units * RATE_PER_UNIT;
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy  hh:mm a");

        String bill =
            "============================================================\n" +
            "                 ELECTRICITY BILL STATEMENT                  \n" +
            "============================================================\n\n" +

            "Billing Date   : " + sdf.format(new Date()) + "\n" +
            "Billing Period : Current Cycle\n\n" +

			"CUSTOMER INFORMATION\n" +
			"------------------------------------------------------------\n" +
			"Customer ID    : " + customerId + "\n" +
			"Customer Name  : " + customerNameField.getText() + "\n" +
			"Address        : " + address + "\n" +
			"Phone Number   : " + formatPhone(phone) + "\n\n" +

            "------------------------------------------------------------\n" +
            "METER READING DETAILS\n" +
            "------------------------------------------------------------\n" +
            String.format("Previous Reading : %d kWh\n", previousReading) +
            String.format("Current Reading  : %d kWh\n", currentReading) +
            String.format("Consumption      : %d kWh\n\n", units) +

            "------------------------------------------------------------\n" +
            "CHARGES SUMMARY\n" +
            "------------------------------------------------------------\n" +
            String.format("Fixed Charge     : ₱ %10.2f\n", FIXED_CHARGE) +
            String.format("Energy Charge    : ₱ %10.2f\n", energyCharge) +
            "------------------------------------------------------------\n" +
            String.format("TOTAL AMOUNT DUE : ₱ %10.2f\n", totalBill) +
            "============================================================\n\n" +

            "Payment Status  : UNPAID\n" +
            "Due Date        : Within 15 days from billing date\n\n" +

            "------------------------------------------------------------\n" +
            "Please pay on or before the due date to avoid disconnection.\n" +
            "Thank you for using our electricity service.\n";

        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        currentReceiptText = bill;
        displayArea.setText(bill);
        displayArea.setCaretPosition(0);
    }
    
    private String generateCustomerId(Connection conn) throws Exception {

        String sql = """
            SELECT MAX(CAST(SUBSTRING(customer_id, 2) AS UNSIGNED))
            FROM customers
        """;

        PreparedStatement pst = conn.prepareStatement(sql);
        ResultSet rs = pst.executeQuery();

        int next = 1;
        if (rs.next() && rs.getInt(1) > 0) {
            next = rs.getInt(1) + 1;
        }

        rs.close();
        pst.close();

        return String.format("C%04d", next);
    }
    
    /* ================= Customers ================= */    
    private void loadCustomerData() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM customers ORDER BY customer_id ASC";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
            	tableModel.addRow(new Object[]{
            		    rs.getString("customer_id"),
            		    rs.getString("customer_name"),
            		    rs.getString("address"),
            		    formatPhone(rs.getString("phone_number")),
            		    rs.getInt("previous_reading"),
            		    rs.getInt("current_reading"),
            		    rs.getInt("units_consumed"),
            		    rs.getDouble("total_bill"),
            		    rs.getString("payment_status"),
            		    rs.getTimestamp("bill_date")
            		});
            }

            rs.close();
            pst.close();
            conn.close();
            applyCustomerRowColors();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
    
    private void saveCustomerEdit(int modelRow) {

        String id = tableModel.getValueAt(modelRow, 0).toString();
        String name = tableModel.getValueAt(modelRow, 1).toString().trim();
        String address = tableModel.getValueAt(modelRow, 2).toString().trim();
        String phone = tableModel.getValueAt(modelRow, 3).toString().replaceAll("\\D", "");
        int prev = Integer.parseInt(tableModel.getValueAt(modelRow, 4).toString());
        int curr = Integer.parseInt(tableModel.getValueAt(modelRow, 5).toString());

        if (name.isEmpty() || address.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name, Address, and Phone are required.");
            loadCustomerData();
            return;
        }

        if (!phone.matches("\\d{10,11}")) {
            JOptionPane.showMessageDialog(this, "Phone number must be 10–11 digits.");
            loadCustomerData();
            return;
        }

        if (curr < prev) {
            JOptionPane.showMessageDialog(this, "Current reading cannot be less than previous.");
            loadCustomerData();
            return;
        }

        int units = curr - prev;
        double totalBill = FIXED_CHARGE + (units * RATE_PER_UNIT);

        try {
            Connection conn = DatabaseConnection.getConnection();

            PreparedStatement pst = conn.prepareStatement("""
                UPDATE customers
                SET customer_name = ?,
                    address = ?,
                    phone_number = ?,
                    previous_reading = ?,
                    current_reading = ?,
                    units_consumed = ?,
                    total_bill = ?
                WHERE customer_id = ?
            """);

            pst.setString(1, name);
            pst.setString(2, address);
            pst.setString(3, phone);
            pst.setInt(4, prev);
            pst.setInt(5, curr);
            pst.setInt(6, units);
            pst.setDouble(7, totalBill);
            pst.setString(8, id);

            pst.executeUpdate();
            pst.close();
            conn.close();
            loadCustomerData();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());           
        }
    }
    
    private void applyCustomerRowColors() {

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                
                String status = getTableValue(
                	    customerTable, tableModel, row, 8	// hidden column
                	).toString();
	              
                if (!isSelected) {
                    if ("PAID".equals(status)) {
                        c.setBackground(new Color(230, 230, 230)); // greyed out
                        c.setForeground(Color.DARK_GRAY);
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
    
                return c;
            }
        };

        for (int i = 0; i < customerTable.getColumnCount(); i++) {
            customerTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    /* ================= Payments ================= */
    private void loadPayments() {
        paymentTableModel.setRowCount(0);

        int count = 0;
        double unpaidSum = 0;
        double paidSum = 0;

        try {
            Connection conn = DatabaseConnection.getConnection();

            String sql = unpaidOnlyCheck != null && unpaidOnlyCheck.isSelected()
                    ? """
                        SELECT customer_id, customer_name, units_consumed,
                               total_bill, payment_status, bill_date, payment_date
                        FROM customers
                        WHERE payment_status='UNPAID'                  
                      """
                    : """
                        SELECT customer_id, customer_name, units_consumed,
                               total_bill, payment_status, bill_date, payment_date
                        FROM customers                        
                      """;

            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {

                String status = rs.getString("payment_status");
                double bill = rs.getDouble("total_bill");

                count++;

                if ("PAID".equals(status)) {
                    paidSum += bill;
                } else {
                    unpaidSum += bill;
                }

                paymentTableModel.addRow(new Object[]{
                    rs.getString("customer_id"),
                    rs.getString("customer_name"),
                    rs.getInt("units_consumed"),
                    bill,
                    status,
                    rs.getTimestamp("bill_date"),
                    rs.getTimestamp("payment_date")
                });
            }

            rs.close();
            pst.close();
            conn.close();

            // update summary labels
            totalBillsLabel.setText("Total Bills: " + count);
            unpaidTotalLabel.setText("UNPAID: ₱" + String.format("%.2f", unpaidSum));
            paidTotalLabel.setText("PAID: ₱" + String.format("%.2f", paidSum));

            // apply row colors AFTER table is populated
            applyPaymentRowColors();
            
            TableRowSorter<?> sorter =
                    (TableRowSorter<?>) paymentTable.getRowSorter();

            if (sorter != null) {
                sorter.setSortKeys(
                    List.of(new RowSorter.SortKey(0, SortOrder.ASCENDING))
                );
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
    
    private void markAsPaid() {

        int viewRow = paymentTable.getSelectedRow();

        if (viewRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a bill to mark as paid."
            );
            return;
        }
       
        String customerId = getTableValue(
        	    paymentTable, paymentTableModel, viewRow, 0
        	).toString();

        	String status = getTableValue(
        	    paymentTable, paymentTableModel, viewRow, 4
        	).toString();

        if ("PAID".equals(status)) {
            JOptionPane.showMessageDialog(
                this,
                "This bill is already marked as PAID."
            );
            return;
        }

        try {
            Connection conn = DatabaseConnection.getConnection();

            String sql = """
                UPDATE customers
                SET payment_status = 'PAID',
                    payment_date = CURRENT_TIMESTAMP
                WHERE customer_id = ?
            """;

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, customerId);
            pst.executeUpdate();

            pst.close();
            conn.close();

            loadPayments();
            loadCustomerData();
            loadSummaryWidgets();
            
            paymentTable.clearSelection();
            deletePaymentBtn.setEnabled(false);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void applyPaymentRowColors() {

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {

                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, col);

                int statusCol = paymentTableModel.findColumn("Status");
                String status = table.getValueAt(row, statusCol).toString();

                if (!isSelected) {
                    if ("PAID".equals(status)) {
                        c.setBackground(new Color(230, 230, 230));
                        c.setForeground(Color.DARK_GRAY);
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }

                return c;
            }
        };

        for (int i = 0; i < paymentTable.getColumnCount(); i++) {
            paymentTable.getColumnModel()
                        .getColumn(i)
                        .setCellRenderer(renderer);
        }
    }

    /* ================= UTILITIES ================= */
    private void loadSummaryWidgets() {
        try {
            Connection conn = DatabaseConnection.getConnection();

            // Total customers
            PreparedStatement pst1 = conn.prepareStatement(
                "SELECT COUNT(*) FROM customers"
            );
            ResultSet rs1 = pst1.executeQuery();
            if (rs1.next()) {
                totalCustomersLabel.setText(
                    "Total Customers: " + rs1.getInt(1)
                );
            }

            

            // Unpaid accounts
            PreparedStatement pst3 = conn.prepareStatement(
                "SELECT COUNT(*) FROM customers WHERE payment_status='UNPAID'"
            );
            ResultSet rs3 = pst3.executeQuery();
            if (rs3.next()) {
                unpaidAccountsLabel.setText(
                    "Unpaid Accounts: " + rs3.getInt(1)
                );
            }

            rs1.close(); rs3.close();
            pst1.close(); pst3.close();
            conn.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void printToFile() {

        if (currentReceiptText == null || currentReceiptText.isBlank()) {
            JOptionPane.showMessageDialog(
                this,
                "No receipt to print. Please generate a bill first."
            );
            return;
        }

        try {
            // Folder name
            File dir = new File("receipts");

            // Create folder if it doesn't exist
            if (!dir.exists()) {
                dir.mkdirs();
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String timestamp = sdf.format(new Date());

            File file = new File(dir, "Bill_" + timestamp + ".txt");

            try (FileWriter fw = new FileWriter(file)) {
                fw.write(currentReceiptText);
            }

            JOptionPane.showMessageDialog(
                this,
                "Receipt saved to:\n" + file.getAbsolutePath()
            );

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void clearFields() {
        customerNameField.setText("");
        addressField.setText("");
        phoneField.setText("");
        unitsTextLabel.setText("");
        displayArea.setText("");
        currentReceiptText = "";
        customerIdValueLabel.setText("---");
        previousReadingField.setText("");
        currentReadingField.setText("");
    }
    
    private String formatPhone(String raw) {

        if (raw == null) return "";

        // Keep digits only
        String digits = raw.replaceAll("\\D", "");

        // 11-digit PH mobile: 09171234567 → 0917-123-4567
        if (digits.length() == 11) {
            return digits.substring(0, 4) + "-"
                 + digits.substring(4, 7) + "-"
                 + digits.substring(7);
        }

        // 10-digit fallback
        if (digits.length() == 10) {
            return digits.substring(0, 3) + "-"
                 + digits.substring(3, 6) + "-"
                 + digits.substring(6);
        }

        // If unexpected length, show raw
        return raw;
    }

    private void deleteCustomer() {

    	int viewRow = customerTable.getSelectedRow();

    	if (viewRow == -1) {
    	    JOptionPane.showMessageDialog(
    	        this,
    	        "Please select a customer to delete."
    	    );
    	    return;
    	}

    	String customerId = getTableValue(
    	    customerTable, tableModel, viewRow, 0
    	).toString();

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete customer " + customerId + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            Connection conn = DatabaseConnection.getConnection();

            PreparedStatement pst = conn.prepareStatement(
                "DELETE FROM customers WHERE customer_id = ?"
            );
            pst.setString(1, customerId);
            pst.executeUpdate();

            pst.close();
            conn.close();

            JOptionPane.showMessageDialog(
                this,
                "Customer deleted successfully."
            );

            loadCustomerData();
            loadPayments();
            loadSummaryWidgets();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
    
    private void deletePayment() {

        int viewRow = paymentTable.getSelectedRow();

        if (viewRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a bill to delete."
            );
            return;
        }
        
        String customerId = getTableValue(
        	    customerTable, tableModel, viewRow, 0
        	).toString();

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete bill for customer " + customerId + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            Connection conn = DatabaseConnection.getConnection();

            PreparedStatement pst = conn.prepareStatement(
                "DELETE FROM customers WHERE customer_id = ?"
            );
            pst.setString(1, customerId);
            pst.executeUpdate();

            pst.close();
            conn.close();

            loadPayments();
            loadCustomerData();
            loadSummaryWidgets();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
    
    /**
     * Safely gets a value from a JTable using view row index.
     * Handles sorting/filtering by converting to model index.
     */
    private Object getTableValue(JTable table, DefaultTableModel model, int viewRow, int column) {

        if (viewRow < 0) return null;

        int modelRow = table.convertRowIndexToModel(viewRow);
        return model.getValueAt(modelRow, column);
    }

}
