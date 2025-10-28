import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.print.PrinterException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a product available in the hardware shop.
 * (Same as the previous console version)
 */
class Product {
    private final String id;
    private final String name;
    private final double price; // Price before tax
    private final double gstRate; // GST rate in percentage (e.g., 18 for 18%)

    public Product(String id, String name, double price, double gstRate) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.gstRate = gstRate;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public double getGstRate() { return gstRate; }

    /**
     * Override toString to display a friendly name in the JComboBox.
     */
    @Override
    public String toString() {
        // Changed $ to ₹ (Indian Rupee symbol)
        return this.name + " (@ \u20B9" + String.format("%.2f", this.price) + ")";
    }
}

/**
 * Represents a single line item in an invoice.
 * (Same as the previous console version)
 */
class LineItem {
    private final Product product;
    private final int quantity;

    public LineItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    // Getters
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }

    public double getTaxableValue() {
        return product.getPrice() * quantity;
    }

    public double getGstAmount() {
        return getTaxableValue() * (product.getGstRate() / 100.0);
    }

    public double getTotalPrice() {
        return getTaxableValue() + getGstAmount();
    }
}

/**
 * Represents the entire customer invoice.
 * (Modified to generate a String instead of printing to console)
 */
class Invoice {
    private final String invoiceNumber;
    private final LocalDate invoiceDate;
    private final String customerName;
    private final List<LineItem> lineItems;

    public Invoice(String customerName) {
        this.invoiceNumber = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.invoiceDate = LocalDate.now();
        this.customerName = (customerName == null || customerName.trim().isEmpty()) ? "Walk-in Customer" : customerName;
        this.lineItems = new ArrayList<>();
    }

    public void addLineItem(LineItem item) {
        lineItems.add(item);
    }

    /**
     * Generates a formatted bill as a String, ready for display or printing.
     */
    public String generateInvoiceText() {
        StringBuilder sb = new StringBuilder();
        double subtotal = 0;
        double totalGst = 0;

        // Header
        sb.append("==================================================================\n");
        sb.append("                         FIXOVA HARDWARE STORE                          \n");
        sb.append("                      123 Main Street, Madurai, TN                      \n");
        sb.append("==================================================================\n");
        sb.append(String.format("Invoice No: %-30s Date: %s\n", 
            invoiceNumber, invoiceDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))));
        sb.append(String.format("Customer Name: %s\n", customerName));
        sb.append("------------------------------------------------------------------\n");
        // Added (₹) to price/amount columns
        sb.append(String.format("%-4s %-25s %-10s %-8s %-10s %-12s\n",
            "S.No", "Item", "Price(₹)", "Qty", "GST Amt(₹)", "Total(₹)"));
        sb.append("------------------------------------------------------------------\n");

        // Line Items
        int serialNumber = 1;
        for (LineItem item : lineItems) {
            Product p = item.getProduct();
            double itemTaxableValue = item.getTaxableValue();
            double itemGst = item.getGstAmount();
            double itemTotal = item.getTotalPrice();

            sb.append(String.format("%-4d %-25s %-10.2f %-8d %-10.2f %-12.2f\n",
                    serialNumber++,
                    p.getName(),
                    p.getPrice(),
                    item.getQuantity(),
                    itemGst,
                    itemTotal));

            subtotal += itemTaxableValue;
            totalGst += itemGst;
        }

        double grandTotal = subtotal + totalGst;

        // Footer (Totals)
        sb.append("------------------------------------------------------------------\n");
        sb.append(String.format("%59s \u20B9%-12.2f\n", "Subtotal:", subtotal));
        sb.append(String.format("%59s \u20B9%-12.2f\n", "Total GST:", totalGst));
        sb.append("==================================================================\n");
        sb.append(String.format("%59s \u20B9%-12.2f\n", "GRAND TOTAL:", grandTotal));
        sb.append("==================================================================\n");
        sb.append("\n               Thank you for your business! Visit again!                \n");
        sb.append("==================================================================\n");

        return sb.toString();
    }
}


/**
 * Main class to run the GUI Billing System.
 */
public class HardwareInvoiceApp extends JFrame {

    // GUI Components
    private final JTextField customerNameField;
    private final JComboBox<Product> productComboBox;
    private final JSpinner quantitySpinner;
    private final JTextArea billTextArea;
    private final JButton addItemButton;
    private final JButton printBillButton;

    // Data
    private final List<Product> inventory;
    private Invoice currentInvoice;

    public HardwareInvoiceApp() {
        // --- 1. Create a sample product inventory ---
        inventory = new ArrayList<>();
        // Updated GST rates as of 2024-2025
        // Most hand tools, power tools, and hardware items are now in the 18% slab.
        inventory.add(new Product("P001", "Hammer", 250.00, 18)); // 18% (Correct)
        inventory.add(new Product("P002", "Screwdriver Set", 450.50, 18)); // 18% (Correct)
        inventory.add(new Product("P003", "Drill Machine", 2500.00, 18)); // Was 28%, moved to 18%
        inventory.add(new Product("P004", "Nails (1kg)", 120.00, 18)); // Was 12%, moved to 18%
        inventory.add(new Product("P005", "Measuring Tape 5m", 150.00, 18)); // Was 12%, moved to 18%
        inventory.add(new Product("P006", "Safety Goggles", 220.75, 18)); // Was 5%, moved to 18%
        
        // --- 2. Setup the main window (JFrame) ---
        setTitle("FixOva Hardware - Billing System");
        setSize(700, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- 3. Create the Input Panel (Top) ---
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add Item"));

        inputPanel.add(new JLabel("Customer Name:"));
        customerNameField = new JTextField(15);
        inputPanel.add(customerNameField);

        inputPanel.add(new JLabel("Product:"));
        productComboBox = new JComboBox<>(inventory.toArray(new Product[0]));
        inputPanel.add(productComboBox);

        inputPanel.add(new JLabel("Quantity:"));
        // Spinner for quantity, min value 1
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        inputPanel.add(quantitySpinner);

        addItemButton = new JButton("Add Item");
        inputPanel.add(addItemButton);

        add(inputPanel, BorderLayout.NORTH);

        // --- 4. Create the Bill Display Area (Center) ---
        billTextArea = new JTextArea();
        billTextArea.setEditable(false);
        // Use a monospaced font so the columns line up perfectly
        billTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        billTextArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        JScrollPane scrollPane = new JScrollPane(billTextArea);
        add(scrollPane, BorderLayout.CENTER);

        // --- 5. Create the Action Panel (Bottom) ---
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        printBillButton = new JButton("Generate & Print Bill");
        actionPanel.add(printBillButton);
        add(actionPanel, BorderLayout.SOUTH);

        // --- 6. Add Event Listeners ---
        
        // "Add Item" button logic
        addItemButton.addActionListener(this::addItemToAction);
        
        // "Print Bill" button logic
        printBillButton.addActionListener(this::printBillAction);
        
        // Initialize with a welcome message
        billTextArea.setText("Welcome! Please add items to the bill.\n\nEnter customer name and press 'Add Item' to start a new invoice.");
    }

    /**
     * Action for the "Add Item" button.
     */
    private void addItemToAction(ActionEvent e) {
        // Start a new invoice if this is the first item
        if (currentInvoice == null) {
            String customerName = customerNameField.getText();
            currentInvoice = new Invoice(customerName);
            // Disable customer name field after starting
            customerNameField.setEnabled(false);
        }

        // Get selected product and quantity
        Product selectedProduct = (Product) productComboBox.getSelectedItem();
        int quantity = (int) quantitySpinner.getValue();
        
        if (selectedProduct == null) return;

        // Add to invoice logic
        currentInvoice.addLineItem(new LineItem(selectedProduct, quantity));

        // Update the text area
        updateBillDisplay();
        
        // Reset quantity to 1
        quantitySpinner.setValue(1);
    }

    /**
     * Action for the "Generate & Print Bill" button.
     */
    private void printBillAction(ActionEvent e) {
        if (currentInvoice == null) {
            JOptionPane.showMessageDialog(this, 
                "The bill is empty. Please add at least one item.", 
                "Empty Bill", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Final update to the bill display, just in case.
        updateBillDisplay();
        
        try {
            // This is the magic line that opens the print dialog
            boolean didPrint = billTextArea.print();
            
            if (didPrint) {
                JOptionPane.showMessageDialog(this, 
                    "Bill has been sent to the printer.", 
                    "Print Successful", 
                    JOptionPane.INFORMATION_MESSAGE);
                // Reset for the next customer
                resetForm();
            } else {
                 JOptionPane.showMessageDialog(this, 
                    "Printing was cancelled.", 
                    "Print Cancelled", 
                    JOptionPane.WARNING_MESSAGE);
            }
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, 
                "Error: Printing failed. " + ex.getMessage(), 
                "Print Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Resets the form for a new invoice.
     */
    private void resetForm() {
        billTextArea.setText("Welcome! Please add items to the bill.\n\nEnter customer name and press 'Add Item' to start a new invoice.");
        customerNameField.setText("");
        customerNameField.setEnabled(true);
        quantitySpinner.setValue(1);
        productComboBox.setSelectedIndex(0);
        currentInvoice = null;
    }

    /**
     * Helper method to refresh the bill text area.
     */
    private void updateBillDisplay() {
        if (currentInvoice != null) {
            billTextArea.setText(currentInvoice.generateInvoiceText());
        }
    }


    /**
     * Main method to run the application.
     */
    public static void main(String[] args) {
        // Set a modern Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set system Look and Feel.");
        }
        
        // Run the GUI on the Event Dispatch Thread (standard Swing practice)
        SwingUtilities.invokeLater(() -> new HardwareInvoiceApp().setVisible(true));
    }
}


